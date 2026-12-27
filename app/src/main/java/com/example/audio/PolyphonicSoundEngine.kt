package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Process
import com.example.model.SongGenre
import com.example.model.SpeedTier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Thread-safe, zero-GC real-time polyphonic synthesizer & K-pop EDM sequencer.
 *
 * Threading model:
 * - UI / coroutine callers only enqueue immutable [AudioCommand] instances into a lock-free
 *   [ConcurrentLinkedQueue].
 * - The dedicated audio mixer thread is the sole owner and mutator of the pre-allocated
 *   fixed-size [voicePool] and sequencer clock state ([bgmStep], [bgmStepAccumSec]), avoiding
 *   array copies, GC pressure, and cross-thread race conditions.
 * - Tile clicks are dynamically harmonized to the currently sounding K-pop chord tones so every
 *   tap blends in-key over the fast-paced soundtrack.
 */
class PolyphonicSoundEngine : SoundController {

    private enum class Timbre {
        TOY_PIANO,
        KPOP_SYNTH,
        TILE_POP_CLICK,
        TILE_POP_CHIME,
        SOFT_PLINK,
        EDM_KICK,
        POP_SNARE_CLAP,
        TRAP_HIHAT,
        PUNCH_BASS,
        ANTHEM_LEAD,
        CHORD_STAB,
        SPARKLE_ARP,
        MISS_OOPS,
        COUNTDOWN_TICK,
        EGG_CRACK
    }

    private class MutableVoice {
        var active: Boolean = false
        var timbre: Timbre = Timbre.TOY_PIANO
        var baseFreqHz: Double = 440.0
        var amplitude: Double = 0.0
        var durationSec: Double = 0.1
        var elapsedSec: Double = 0.0
        var noiseSeed: Int = 0x13579BDF

        fun assign(
            timbre: Timbre,
            baseFreqHz: Double,
            amplitude: Double,
            durationSec: Double,
            noiseSeed: Int = 0x13579BDF
        ) {
            this.active = true
            this.timbre = timbre
            this.baseFreqHz = baseFreqHz
            this.amplitude = amplitude
            this.durationSec = durationSec
            this.elapsedSec = 0.0
            this.noiseSeed = noiseSeed
        }
    }

    private sealed interface AudioCommand {
        data class SetSoundEnabled(val enabled: Boolean) : AudioCommand
        data class StartBgm(
            val stageNumber: Int,
            val bpm: Double,
            val intensity: Int,
            val resetPattern: Boolean
        ) : AudioCommand
        data class UpdateBgm(val bpm: Double, val intensity: Int) : AudioCommand
        data object PauseBgm : AudioCommand
        data object StopBgm : AudioCommand
        data class TriggerVoice(
            val timbre: Timbre,
            val freqHz: Double,
            val amplitude: Double,
            val durationSec: Double,
            val noiseSeed: Int = 0x13579BDF
        ) : AudioCommand
        data class TriggerHarmonicTilePop(
            val lane: Int,
            val laneCount: Int,
            val genre: SongGenre
        ) : AudioCommand
        data class TriggerHarmonicPlink(val lane: Int) : AudioCommand
    }

    private val sampleRate = 22050
    private val chunkSamples = 512
    private val voicePool = Array(32) { MutableVoice() }
    private val commandQueue = ConcurrentLinkedQueue<AudioCommand>()
    private val jingleScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var isRunning = false

    @Volatile
    private var soundEnabledHint = true

    // Audio-thread-exclusive state (never mutated outside renderBlock!)
    private var audioSoundEnabled = true
    private var bgmPlaying = false
    private var bgmBpm = 140.0
    private var bgmStageNumber = 1
    private var bgmIntensity = 0
    private var bgmStep = 0 // 0..63 (4-bar 16th-note loop)
    private var bgmStepAccumSec = 0.0
    private var harmonicClickCounter = 0

    private var audioThread: Thread? = null
    private var audioTrack: AudioTrack? = null

    override fun start() {
        if (isRunning) return
        try {
            val minBufBytes = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            if (minBufBytes <= 0) return

            val bufferBytes = maxOf(minBufBytes, chunkSamples * 4)
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            track.play()
            audioTrack = track
            isRunning = true

            audioThread = Thread({
                try {
                    Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
                } catch (_: Throwable) {
                    // Ignore priority restrictions on host JVMs
                }
                val pcmBuffer = ShortArray(chunkSamples)
                val dt = 1.0 / sampleRate
                while (isRunning) {
                    renderBlock(pcmBuffer, dt)
                    try {
                        track.write(pcmBuffer, 0, pcmBuffer.size)
                    } catch (_: Throwable) {
                        break
                    }
                }
            }, "PoppyTilesAudioMixer").apply {
                isDaemon = true
                start()
            }
        } catch (_: Throwable) {
            isRunning = false
        }
    }

    override fun setSoundEnabled(enabled: Boolean) {
        soundEnabledHint = enabled
        commandQueue.offer(AudioCommand.SetSoundEnabled(enabled))
    }

    override fun startKpopBgm(
        stageNumber: Int,
        bpm: Float,
        speedTier: SpeedTier,
        resetPattern: Boolean
    ) {
        commandQueue.offer(
            AudioCommand.StartBgm(
                stageNumber = stageNumber,
                bpm = bpm.toDouble().coerceIn(120.0, 195.0),
                intensity = speedTierToIntensity(speedTier),
                resetPattern = resetPattern
            )
        )
    }

    override fun updateKpopBgmDynamic(bpm: Float, speedTier: SpeedTier) {
        commandQueue.offer(
            AudioCommand.UpdateBgm(
                bpm = bpm.toDouble().coerceIn(120.0, 195.0),
                intensity = speedTierToIntensity(speedTier)
            )
        )
    }

    override fun pauseKpopBgm() {
        commandQueue.offer(AudioCommand.PauseBgm)
    }

    override fun stopKpopBgm() {
        commandQueue.offer(AudioCommand.StopBgm)
    }

    override fun playTileClickPopChime(lane: Int, laneCount: Int, genre: SongGenre) {
        if (!soundEnabledHint) return
        commandQueue.offer(AudioCommand.TriggerHarmonicTilePop(lane, laneCount, genre))
    }

    override fun playEmptyLanePlink(lane: Int) {
        if (!soundEnabledHint) return
        commandQueue.offer(AudioCommand.TriggerHarmonicPlink(lane))
    }

    override fun playMissOops() {
        if (!soundEnabledHint) return
        jingleScope.launch {
            enqueueVoice(Timbre.MISS_OOPS, midiToHz(67), 0.38, 0.18)
            delay(130L)
            enqueueVoice(Timbre.MISS_OOPS, midiToHz(62), 0.36, 0.28)
        }
    }

    override fun playCountdownTick(number: Int) {
        if (!soundEnabledHint) return
        val pitch = when (number) {
            3 -> 72
            2 -> 76
            1 -> 79
            else -> 84
        }
        enqueueVoice(
            timbre = Timbre.COUNTDOWN_TICK,
            freqHz = midiToHz(pitch),
            amplitude = if (number == 0) 0.48 else 0.38,
            durationSec = if (number == 0) 0.36 else 0.20
        )
        if (number == 0) {
            enqueueVoice(Timbre.TILE_POP_CHIME, midiToHz(88), 0.34, 0.38)
        }
    }

    override fun playEggCrack(crackStage: Int) {
        if (!soundEnabledHint) return
        val basePitch = when (crackStage) {
            1 -> 64
            2 -> 69
            else -> 76
        }
        enqueueVoice(Timbre.EGG_CRACK, midiToHz(basePitch), 0.45, 0.25)
        enqueueVoice(Timbre.KPOP_SYNTH, midiToHz(basePitch + 12), 0.26, 0.32)
    }

    override fun playStageClearFanfare() {
        if (!soundEnabledHint) return
        val notes = listOf(60, 64, 67, 72, 76, 79, 84)
        jingleScope.launch {
            notes.forEachIndexed { idx, midi ->
                enqueueVoice(Timbre.ANTHEM_LEAD, midiToHz(midi), 0.32, 0.45)
                if (idx < notes.lastIndex) delay(65L)
            }
        }
    }

    override fun playEggHatchCelebration(signatureJingle: List<Int>) {
        if (!soundEnabledHint) return
        jingleScope.launch {
            val sparkleArp = listOf(72, 76, 79, 84, 88, 91)
            sparkleArp.forEach { midi ->
                enqueueVoice(Timbre.KPOP_SYNTH, midiToHz(midi), 0.30, 0.48)
                delay(52L)
            }
            delay(110L)
            playToyJingle(signatureJingle)
        }
    }

    override fun playToyJingle(midiNotes: List<Int>) {
        if (!soundEnabledHint || midiNotes.isEmpty()) return
        jingleScope.launch {
            midiNotes.forEachIndexed { idx, midi ->
                enqueueVoice(
                    timbre = if (idx % 2 == 0) Timbre.TOY_PIANO else Timbre.KPOP_SYNTH,
                    freqHz = midiToHz(midi),
                    amplitude = 0.36,
                    durationSec = 0.40
                )
                delay(100L)
            }
        }
    }

    override fun release() {
        isRunning = false
        commandQueue.clear()
        jingleScope.cancel()
        try {
            audioThread?.join(250)
        } catch (_: InterruptedException) {
            // Ignore
        }
        try {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.release()
        } catch (_: Throwable) {
            // Ignore
        }
        audioTrack = null
        audioThread = null
    }

    private fun enqueueVoice(
        timbre: Timbre,
        freqHz: Double,
        amplitude: Double,
        durationSec: Double
    ) {
        commandQueue.offer(AudioCommand.TriggerVoice(timbre, freqHz, amplitude, durationSec))
    }

    private fun speedTierToIntensity(tier: SpeedTier): Int = when (tier) {
        SpeedTier.SLOW -> 0
        SpeedTier.MEDIUM -> 1
        SpeedTier.FAST -> 2
    }

    private fun drainCommandsOnAudioThread() {
        while (true) {
            val cmd = commandQueue.poll() ?: break
            when (cmd) {
                is AudioCommand.SetSoundEnabled -> {
                    audioSoundEnabled = cmd.enabled
                    if (!cmd.enabled) {
                        clearVoicePoolOnAudioThread()
                    }
                }
                is AudioCommand.StartBgm -> {
                    bgmStageNumber = cmd.stageNumber
                    bgmBpm = cmd.bpm
                    bgmIntensity = cmd.intensity
                    if (cmd.resetPattern) {
                        bgmStep = 0
                        bgmStepAccumSec = 0.0
                    }
                    bgmPlaying = true
                }
                is AudioCommand.UpdateBgm -> {
                    bgmBpm = cmd.bpm
                    bgmIntensity = cmd.intensity
                }
                AudioCommand.PauseBgm -> {
                    bgmPlaying = false
                }
                AudioCommand.StopBgm -> {
                    bgmPlaying = false
                    bgmStep = 0
                    bgmStepAccumSec = 0.0
                }
                is AudioCommand.TriggerVoice -> {
                    if (audioSoundEnabled) {
                        allocateVoiceOnAudioThread(
                            timbre = cmd.timbre,
                            freqHz = cmd.freqHz,
                            amplitude = cmd.amplitude,
                            durationSec = cmd.durationSec,
                            noiseSeed = cmd.noiseSeed
                        )
                    }
                }
                is AudioCommand.TriggerHarmonicTilePop -> {
                    if (audioSoundEnabled) {
                        triggerChordHarmonizedTilePop(cmd.lane, cmd.laneCount, cmd.genre)
                    }
                }
                is AudioCommand.TriggerHarmonicPlink -> {
                    if (audioSoundEnabled) {
                        val track = KpopTrackCatalog.forStage(bgmStageNumber)
                        val barIdx = (bgmStep / 16) % 4
                        val rootMidi = track.chordRoots[barIdx]
                        val thirdOffset = track.chordThirds[barIdx]
                        val chordOffsets = intArrayOf(12, 12 + thirdOffset, 19, 24)
                        val pitch = rootMidi + chordOffsets[cmd.lane.coerceIn(0, chordOffsets.lastIndex)]
                        allocateVoiceOnAudioThread(
                            timbre = Timbre.SOFT_PLINK,
                            freqHz = midiToHz(pitch),
                            amplitude = 0.14,
                            durationSec = 0.13
                        )
                    }
                }
            }
        }
    }

    /**
     * Synthesizes a tactile bubble-pop transient plus a bright chime quantized directly to the
     * active bar's K-pop chord tones (root, 3rd, 5th, octave/9th) so tile clicks always sound
     * exciting and 100% consonant with the background track.
     */
    private fun triggerChordHarmonizedTilePop(lane: Int, laneCount: Int, genre: SongGenre) {
        val track = KpopTrackCatalog.forStage(bgmStageNumber)
        val barIdx = (bgmStep / 16) % 4
        val rootMidi = track.chordRoots[barIdx]
        val thirdOffset = track.chordThirds[barIdx]

        // Ascending consonant chord intervals mapped cleanly across lanes
        val chordTones = if (laneCount <= 3) {
            intArrayOf(24, 24 + thirdOffset, 31)
        } else {
            intArrayOf(24, 24 + thirdOffset, 31, 36)
        }
        val safeLane = lane.coerceIn(0, chordTones.lastIndex)
        val sparkleLift = if ((harmonicClickCounter++ % 4) == 3) 2 else 0 // Occasional bright 9th shimmer
        val targetMidi = (rootMidi + chordTones[safeLane] + if (safeLane == 0) sparkleLift else 0)
            .coerceIn(68, 96)

        // Layer 1: Crisp percussive bubble-pop transient
        allocateVoiceOnAudioThread(
            timbre = Timbre.TILE_POP_CLICK,
            freqHz = 420.0 + safeLane * 55.0,
            amplitude = 0.48,
            durationSec = 0.058
        )
        // Layer 2: Harmonized sparkling chime cut cleanly above the K-pop track
        allocateVoiceOnAudioThread(
            timbre = if (genre == SongGenre.KPOP) Timbre.TILE_POP_CHIME else Timbre.TOY_PIANO,
            freqHz = midiToHz(targetMidi),
            amplitude = 0.50,
            durationSec = 0.34
        )
    }

    private fun clearVoicePoolOnAudioThread() {
        for (i in voicePool.indices) {
            voicePool[i].active = false
        }
    }

    private fun allocateVoiceOnAudioThread(
        timbre: Timbre,
        freqHz: Double,
        amplitude: Double,
        durationSec: Double,
        noiseSeed: Int = 0x13579BDF
    ) {
        var oldestIndex = 0
        var oldestProgress = -1.0
        for (i in voicePool.indices) {
            val v = voicePool[i]
            if (!v.active) {
                v.assign(timbre, freqHz, amplitude, durationSec, noiseSeed)
                return
            }
            val progress = v.elapsedSec / v.durationSec
            if (progress > oldestProgress) {
                oldestProgress = progress
                oldestIndex = i
            }
        }
        voicePool[oldestIndex].assign(timbre, freqHz, amplitude, durationSec, noiseSeed)
    }

    private fun triggerKpopSequencerStep(step: Int) {
        val track = KpopTrackCatalog.forStage(bgmStageNumber)
        val barIdx = (step / 16) % 4
        val stepInBar = step % 16
        val rootMidi = track.chordRoots[barIdx]
        val thirdOffset = track.chordThirds[barIdx]
        val intensity = bgmIntensity
        val isFinalBuildBar = barIdx == 3 && stepInBar >= 12

        if (stepInBar in track.kickSteps || (isFinalBuildBar && stepInBar % 2 == 0)) {
            allocateVoiceOnAudioThread(Timbre.EDM_KICK, 178.0, 0.27, 0.115)
        }

        if (stepInBar in track.snareSteps || (isFinalBuildBar && intensity >= 1)) {
            allocateVoiceOnAudioThread(
                timbre = Timbre.POP_SNARE_CLAP,
                freqHz = 1400.0,
                amplitude = if (isFinalBuildBar) 0.13 else 0.16,
                durationSec = 0.085,
                noiseSeed = 0x2468ACE1 xor (step * 7919)
            )
        }

        val playHat = when (intensity) {
            0 -> stepInBar % 2 == 1
            1 -> stepInBar % 2 == 1 || stepInBar % 4 == 2 || stepInBar == 14
            else -> true
        }
        if (playHat) {
            val accented = stepInBar % 4 == 2 || isFinalBuildBar
            allocateVoiceOnAudioThread(
                timbre = Timbre.TRAP_HIHAT,
                freqHz = 5200.0,
                amplitude = if (accented) 0.085 else 0.048,
                durationSec = if (accented) 0.040 else 0.024,
                noiseSeed = 0x13579BD3 xor (step * 4999)
            )
        }

        val bassOffset = track.bassPattern[stepInBar]
        if (bassOffset >= 0) {
            allocateVoiceOnAudioThread(
                timbre = Timbre.PUNCH_BASS,
                freqHz = midiToHz(rootMidi - 12 + bassOffset),
                amplitude = 0.18,
                durationSec = 0.125
            )
        }

        if (stepInBar in track.stabSteps) {
            val stabAmp = if (intensity >= 1) 0.095 else 0.075
            allocateVoiceOnAudioThread(Timbre.CHORD_STAB, midiToHz(rootMidi + 12), stabAmp, 0.13)
            allocateVoiceOnAudioThread(
                Timbre.CHORD_STAB,
                midiToHz(rootMidi + 12 + thirdOffset),
                stabAmp * 0.85,
                0.13
            )
            allocateVoiceOnAudioThread(
                Timbre.CHORD_STAB,
                midiToHz(rootMidi + 19),
                stabAmp * 0.85,
                0.13
            )
        }

        if (step % 2 == 0) {
            val leadIndex = (step / 2) % track.leadOffsets.size
            val offset = track.leadOffsets[leadIndex]
            if (offset >= 0) {
                allocateVoiceOnAudioThread(
                    timbre = Timbre.ANTHEM_LEAD,
                    freqHz = midiToHz(rootMidi + offset),
                    amplitude = if (intensity == 2) 0.145 else 0.125,
                    durationSec = 0.19
                )
            }
        }

        if (intensity >= 1 || stepInBar % 4 == 0) {
            val arpInterval = track.arpIntervals[stepInBar % track.arpIntervals.size]
            allocateVoiceOnAudioThread(
                timbre = Timbre.SPARKLE_ARP,
                freqHz = midiToHz(rootMidi + arpInterval + 12),
                amplitude = if (intensity == 2) 0.075 else 0.052,
                durationSec = 0.09
            )
        }
    }

    private fun renderBlock(buffer: ShortArray, dt: Double) {
        drainCommandsOnAudioThread()

        if (!audioSoundEnabled) {
            buffer.fill(0)
            return
        }

        val stepDurationSec = 60.0 / bgmBpm / 4.0

        for (i in buffer.indices) {
            if (bgmPlaying) {
                bgmStepAccumSec += dt
                if (bgmStepAccumSec >= stepDurationSec) {
                    bgmStepAccumSec -= stepDurationSec
                    triggerKpopSequencerStep(bgmStep)
                    bgmStep = (bgmStep + 1) % 64
                }
            }

            var mix = 0.0
            for (vIdx in voicePool.indices) {
                val v = voicePool[vIdx]
                if (!v.active) continue
                val t = v.elapsedSec
                if (t >= v.durationSec) {
                    v.active = false
                    continue
                }
                mix += sampleVoice(v, t)
                val nextT = t + dt
                v.elapsedSec = nextT
                if (nextT >= v.durationSec) {
                    v.active = false
                }
            }

            if (mix == 0.0) {
                buffer[i] = 0
            } else {
                val softClipped = tanh(mix * 0.90)
                buffer[i] = (softClipped * Short.MAX_VALUE * 0.88).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    .toShort()
            }
        }
    }

    private fun sampleVoice(v: MutableVoice, t: Double): Double {
        val norm = (t / v.durationSec).coerceIn(0.0, 1.0)
        val twoPi = 2.0 * PI

        return when (v.timbre) {
            Timbre.TOY_PIANO -> {
                val attack = (t / 0.005).coerceIn(0.0, 1.0)
                val env = attack * exp(-5.0 * norm)
                val f = v.baseFreqHz
                (0.68 * sin(twoPi * f * t) + 0.22 * sin(twoPi * f * 2.0 * t) + 0.10 * sin(twoPi * f * 3.0 * t)) *
                    env * v.amplitude
            }
            Timbre.KPOP_SYNTH -> {
                val attack = (t / 0.006).coerceIn(0.0, 1.0)
                val env = attack * exp(-4.5 * norm)
                val f = v.baseFreqHz
                (0.56 * sin(twoPi * f * t) + 0.24 * sin(twoPi * f * 2.004 * t) +
                    0.14 * sin(twoPi * f * 3.0 * t) + 0.06 * sin(twoPi * f * 4.0 * t)) *
                    env * v.amplitude
            }
            Timbre.TILE_POP_CLICK -> {
                val attack = (t / 0.002).coerceIn(0.0, 1.0)
                val env = attack * exp(-9.0 * norm)
                val sweepFreq = v.baseFreqHz * (1.0 + 1.55 * norm)
                (0.80 * sin(twoPi * sweepFreq * t) + 0.20 * sin(twoPi * sweepFreq * 2.0 * t)) *
                    env * v.amplitude
            }
            Timbre.TILE_POP_CHIME -> {
                val attack = (t / 0.003).coerceIn(0.0, 1.0)
                val env = attack * exp(-5.2 * norm)
                val f = v.baseFreqHz
                (0.52 * sin(twoPi * f * t) + 0.28 * sin(twoPi * f * 2.0 * t) +
                    0.14 * sin(twoPi * f * 3.0 * t) + 0.06 * sin(twoPi * f * 5.0 * t)) *
                    env * v.amplitude
            }
            Timbre.SOFT_PLINK -> {
                val attack = (t / 0.004).coerceIn(0.0, 1.0)
                val env = attack * exp(-9.5 * norm)
                sin(twoPi * v.baseFreqHz * t) * env * v.amplitude
            }
            Timbre.EDM_KICK -> {
                val attack = (t / 0.0015).coerceIn(0.0, 1.0)
                val env = attack * exp(-7.2 * norm)
                val freq = 44.0 + (v.baseFreqHz - 44.0) * exp(-21.0 * norm)
                val click = sin(twoPi * 1100.0 * t) * exp(-42.0 * norm) * 0.28
                (sin(twoPi * freq * t) + click) * env * v.amplitude
            }
            Timbre.POP_SNARE_CLAP -> {
                val env = exp(-11.5 * norm)
                val noise = nextWhiteNoise(v)
                val snap = sin(twoPi * 265.0 * t) * exp(-17.0 * norm)
                (0.76 * noise + 0.24 * snap) * env * v.amplitude
            }
            Timbre.TRAP_HIHAT -> {
                val env = exp(-15.5 * norm)
                nextWhiteNoise(v) * env * v.amplitude
            }
            Timbre.PUNCH_BASS -> {
                val attack = (t / 0.003).coerceIn(0.0, 1.0)
                val env = attack * exp(-5.6 * norm)
                val f = v.baseFreqHz * (1.0 + 0.04 * exp(-25.0 * norm))
                (0.58 * sin(twoPi * f * t) + 0.26 * sin(twoPi * f * 2.0 * t) +
                    0.11 * sin(twoPi * f * 3.0 * t) + 0.05 * sin(twoPi * f * 4.0 * t)) *
                    env * v.amplitude
            }
            Timbre.ANTHEM_LEAD -> {
                val attack = (t / 0.006).coerceIn(0.0, 1.0)
                val env = attack * exp(-3.4 * norm)
                val f = v.baseFreqHz
                val saw1 = fastSaw(f * t)
                val saw2 = fastSaw(f * 1.006 * t)
                val saw3 = fastSaw(f * 0.994 * t)
                ((saw1 + saw2 + saw3) * 0.24 + 0.28 * sin(twoPi * f * t)) * env * v.amplitude
            }
            Timbre.CHORD_STAB -> {
                val attack = (t / 0.003).coerceIn(0.0, 1.0)
                val env = attack * exp(-7.2 * norm)
                val f = v.baseFreqHz
                (0.50 * fastSaw(f * t) + 0.35 * sin(twoPi * f * t) + 0.15 * sin(twoPi * f * 2.0 * t)) *
                    env * v.amplitude
            }
            Timbre.SPARKLE_ARP -> {
                val attack = (t / 0.002).coerceIn(0.0, 1.0)
                val env = attack * exp(-8.0 * norm)
                val f = v.baseFreqHz
                (0.65 * sin(twoPi * f * t) + 0.35 * sin(twoPi * f * 2.005 * t)) * env * v.amplitude
            }
            Timbre.MISS_OOPS -> {
                val attack = (t / 0.008).coerceIn(0.0, 1.0)
                val env = attack * exp(-4.8 * norm)
                val f = v.baseFreqHz * (1.0 - 0.08 * norm)
                (0.78 * sin(twoPi * f * t) + 0.22 * sin(twoPi * f * 2.0 * t)) * env * v.amplitude
            }
            Timbre.COUNTDOWN_TICK -> {
                val attack = (t / 0.004).coerceIn(0.0, 1.0)
                val env = attack * exp(-6.2 * norm)
                val f = v.baseFreqHz
                (0.70 * sin(twoPi * f * t) + 0.30 * sin(twoPi * f * 2.0 * t)) * env * v.amplitude
            }
            Timbre.EGG_CRACK -> {
                val attack = (t / 0.003).coerceIn(0.0, 1.0)
                val env = attack * exp(-10.5 * norm)
                (sin(twoPi * v.baseFreqHz * t) + 0.45 * sin(twoPi * v.baseFreqHz * 2.75 * t)) *
                    env * v.amplitude
            }
        }
    }

    private fun fastSaw(phaseCycles: Double): Double {
        val frac = phaseCycles - floor(phaseCycles)
        val raw = 2.0 * frac - 1.0
        return 0.65 * raw + 0.35 * sin(2.0 * PI * frac)
    }

    private fun nextWhiteNoise(v: MutableVoice): Double {
        var x = v.noiseSeed
        x = x xor (x shl 13)
        x = x xor (x ushr 17)
        x = x xor (x shl 5)
        v.noiseSeed = x
        return (x.toDouble() / Int.MAX_VALUE.toDouble())
    }

    private fun midiToHz(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)
}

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
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Low-latency offline polyphonic synthesizer & high-energy K-pop EDM sequencer for Poppy Tiles.
 * Runs 10 distinct 64-step anthemic K-pop tracks with soaring supersaw leads, punchy chord stabs,
 * festival EDM kicks, trap/dance hi-hat rolls, and dynamic intensity scaling—layered cleanly beneath
 * crisp tactile pop-chime tile click sounds.
 */
class PolyphonicSoundEngine {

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

    private class SynthVoice(
        val timbre: Timbre,
        val baseFreqHz: Double,
        val amplitude: Double,
        val durationSec: Double,
        var elapsedSec: Double = 0.0,
        var noiseSeed: Int = 0x13579BDF
    )

    private val sampleRate = 22050
    private val chunkSamples = 512
    private val voices = CopyOnWriteArrayList<SynthVoice>()
    private val jingleScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var isRunning = false

    @Volatile
    private var soundEnabled = true

    @Volatile
    private var bgmPlaying = false

    @Volatile
    private var bgmBpm = 140.0

    @Volatile
    private var bgmStageNumber = 1

    @Volatile
    private var bgmIntensity = 0 // 0 = Warm-Up, 1 = Groove!, 2 = Super Star!

    private var bgmStep = 0 // 0..63 (4-bar 16th-note loop)
    private var bgmStepAccumSec = 0.0

    private var audioThread: Thread? = null
    private var audioTrack: AudioTrack? = null

    fun start() {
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

    fun setSoundEnabled(enabled: Boolean) {
        soundEnabled = enabled
        if (!enabled) {
            voices.clear()
        }
    }

    fun startKpopBgm(
        stageNumber: Int,
        bpm: Float,
        speedTier: SpeedTier = SpeedTier.SLOW,
        resetPattern: Boolean = false
    ) {
        bgmStageNumber = stageNumber
        bgmBpm = bpm.toDouble().coerceIn(120.0, 195.0)
        bgmIntensity = speedTierToIntensity(speedTier)
        if (resetPattern) {
            bgmStep = 0
            bgmStepAccumSec = 0.0
        }
        bgmPlaying = true
    }

    fun updateKpopBgmDynamic(bpm: Float, speedTier: SpeedTier) {
        bgmBpm = bpm.toDouble().coerceIn(120.0, 195.0)
        bgmIntensity = speedTierToIntensity(speedTier)
    }

    fun pauseKpopBgm() {
        bgmPlaying = false
    }

    fun stopKpopBgm() {
        bgmPlaying = false
        bgmStep = 0
        bgmStepAccumSec = 0.0
    }

    /**
     * Crisp, juicy pop-click layered with a bright sparkling chime pitched to the tapped tile
     * so every tap cuts cleanly through the high-energy K-pop anthem soundtrack.
     */
    fun playTileClickPopChime(midiPitch: Int, genre: SongGenre) {
        if (!soundEnabled) return
        val liftedPitch = if (midiPitch < 70) midiPitch + 12 else midiPitch
        val chimeFreq = midiToHz(liftedPitch)

        addVoice(
            SynthVoice(
                timbre = Timbre.TILE_POP_CLICK,
                baseFreqHz = 420.0 + (liftedPitch % 12) * 20.0,
                amplitude = 0.50,
                durationSec = 0.06
            )
        )
        addVoice(
            SynthVoice(
                timbre = if (genre == SongGenre.KPOP) Timbre.TILE_POP_CHIME else Timbre.TOY_PIANO,
                baseFreqHz = chimeFreq,
                amplitude = 0.52,
                durationSec = 0.34
            )
        )
    }

    fun playEmptyLanePlink(lane: Int) {
        if (!soundEnabled) return
        val pentatonic = intArrayOf(64, 67, 69, 72)
        val pitch = pentatonic[lane.coerceIn(0, pentatonic.lastIndex)]
        addVoice(
            SynthVoice(
                timbre = Timbre.SOFT_PLINK,
                baseFreqHz = midiToHz(pitch),
                amplitude = 0.14,
                durationSec = 0.13
            )
        )
    }

    fun playMissOops() {
        if (!soundEnabled) return
        jingleScope.launch {
            addVoice(
                SynthVoice(
                    timbre = Timbre.MISS_OOPS,
                    baseFreqHz = midiToHz(67),
                    amplitude = 0.38,
                    durationSec = 0.18
                )
            )
            delay(130L)
            addVoice(
                SynthVoice(
                    timbre = Timbre.MISS_OOPS,
                    baseFreqHz = midiToHz(62),
                    amplitude = 0.36,
                    durationSec = 0.28
                )
            )
        }
    }

    fun playCountdownTick(number: Int) {
        if (!soundEnabled) return
        val pitch = when (number) {
            3 -> 72
            2 -> 76
            1 -> 79
            else -> 84
        }
        addVoice(
            SynthVoice(
                timbre = Timbre.COUNTDOWN_TICK,
                baseFreqHz = midiToHz(pitch),
                amplitude = if (number == 0) 0.48 else 0.38,
                durationSec = if (number == 0) 0.36 else 0.20
            )
        )
        if (number == 0) {
            addVoice(
                SynthVoice(
                    timbre = Timbre.TILE_POP_CHIME,
                    baseFreqHz = midiToHz(88),
                    amplitude = 0.34,
                    durationSec = 0.38
                )
            )
        }
    }

    fun playEggCrack(crackStage: Int) {
        if (!soundEnabled) return
        val basePitch = when (crackStage) {
            1 -> 64
            2 -> 69
            else -> 76
        }
        addVoice(
            SynthVoice(
                timbre = Timbre.EGG_CRACK,
                baseFreqHz = midiToHz(basePitch),
                amplitude = 0.45,
                durationSec = 0.25
            )
        )
        addVoice(
            SynthVoice(
                timbre = Timbre.KPOP_SYNTH,
                baseFreqHz = midiToHz(basePitch + 12),
                amplitude = 0.26,
                durationSec = 0.32
            )
        )
    }

    fun playStageClearFanfare() {
        if (!soundEnabled) return
        val notes = listOf(60, 64, 67, 72, 76, 79, 84)
        jingleScope.launch {
            notes.forEachIndexed { idx, midi ->
                addVoice(
                    SynthVoice(
                        timbre = Timbre.ANTHEM_LEAD,
                        baseFreqHz = midiToHz(midi),
                        amplitude = 0.32,
                        durationSec = 0.45
                    )
                )
                if (idx < notes.lastIndex) delay(65L)
            }
        }
    }

    fun playEggHatchCelebration(signatureJingle: List<Int>) {
        if (!soundEnabled) return
        jingleScope.launch {
            val sparkleArp = listOf(72, 76, 79, 84, 88, 91)
            sparkleArp.forEach { midi ->
                addVoice(
                    SynthVoice(
                        timbre = Timbre.KPOP_SYNTH,
                        baseFreqHz = midiToHz(midi),
                        amplitude = 0.30,
                        durationSec = 0.48
                    )
                )
                delay(52L)
            }
            delay(110L)
            playToyJingle(signatureJingle)
        }
    }

    fun playToyJingle(midiNotes: List<Int>) {
        if (!soundEnabled || midiNotes.isEmpty()) return
        jingleScope.launch {
            midiNotes.forEachIndexed { idx, midi ->
                addVoice(
                    SynthVoice(
                        timbre = if (idx % 2 == 0) Timbre.TOY_PIANO else Timbre.KPOP_SYNTH,
                        baseFreqHz = midiToHz(midi),
                        amplitude = 0.36,
                        durationSec = 0.40
                    )
                )
                delay(100L)
            }
        }
    }

    fun release() {
        isRunning = false
        bgmPlaying = false
        voices.clear()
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

    private fun speedTierToIntensity(tier: SpeedTier): Int = when (tier) {
        SpeedTier.SLOW -> 0
        SpeedTier.MEDIUM -> 1
        SpeedTier.FAST -> 2
    }

    private fun addVoice(voice: SynthVoice) {
        if (voices.size >= 30) {
            voices.removeAt(0)
        }
        voices.add(voice)
    }

    private fun triggerKpopSequencerStep(step: Int) {
        val track = KpopTrackCatalog.forStage(bgmStageNumber)
        val barIdx = (step / 16) % 4
        val stepInBar = step % 16
        val rootMidi = track.chordRoots[barIdx]
        val thirdOffset = track.chordThirds[barIdx]
        val intensity = bgmIntensity
        val isFinalBuildBar = barIdx == 3 && stepInBar >= 12

        // 1. Punchy Festival EDM Kick (plus exciting build-up fill at end of Bar 4!)
        if (stepInBar in track.kickSteps || (isFinalBuildBar && stepInBar % 2 == 0)) {
            addVoice(
                SynthVoice(
                    timbre = Timbre.EDM_KICK,
                    baseFreqHz = 178.0,
                    amplitude = 0.27,
                    durationSec = 0.115
                )
            )
        }

        // 2. Crisp Snare/Clap Pop (plus rapid snare build roll on final 2 beats of Bar 4!)
        if (stepInBar in track.snareSteps || (isFinalBuildBar && intensity >= 1)) {
            addVoice(
                SynthVoice(
                    timbre = Timbre.POP_SNARE_CLAP,
                    baseFreqHz = 1400.0,
                    amplitude = if (isFinalBuildBar) 0.13 else 0.16,
                    durationSec = 0.085,
                    noiseSeed = 0x2468ACE1 xor (step * 7919)
                )
            )
        }

        // 3. Fast Driving 16th-Note Trap/Dance Hi-Hats (denser in Groove! and Super Star!)
        val playHat = when (intensity) {
            0 -> stepInBar % 2 == 1
            1 -> stepInBar % 2 == 1 || stepInBar % 4 == 2 || stepInBar == 14
            else -> true // Full relentless 16th-note concert hi-hat drive in Super Star!
        }
        if (playHat) {
            val accented = stepInBar % 4 == 2 || isFinalBuildBar
            addVoice(
                SynthVoice(
                    timbre = Timbre.TRAP_HIHAT,
                    baseFreqHz = 5200.0,
                    amplitude = if (accented) 0.085 else 0.048,
                    durationSec = if (accented) 0.040 else 0.024,
                    noiseSeed = 0x13579BD3 xor (step * 4999)
                )
            )
        }

        // 4. Driving Punchy Octave Synth Bass
        val bassOffset = track.bassPattern[stepInBar]
        if (bassOffset >= 0) {
            addVoice(
                SynthVoice(
                    timbre = Timbre.PUNCH_BASS,
                    baseFreqHz = midiToHz(rootMidi - 12 + bassOffset),
                    amplitude = 0.18,
                    durationSec = 0.125
                )
            )
        }

        // 5. Fierce K-Pop Synth-Brass Chord Stabs (root + 3rd + 5th)
        if (stepInBar in track.stabSteps) {
            val stabAmp = if (intensity >= 1) 0.095 else 0.075
            addVoice(
                SynthVoice(
                    timbre = Timbre.CHORD_STAB,
                    baseFreqHz = midiToHz(rootMidi + 12),
                    amplitude = stabAmp,
                    durationSec = 0.13
                )
            )
            addVoice(
                SynthVoice(
                    timbre = Timbre.CHORD_STAB,
                    baseFreqHz = midiToHz(rootMidi + 12 + thirdOffset),
                    amplitude = stabAmp * 0.85,
                    durationSec = 0.13
                )
            )
            addVoice(
                SynthVoice(
                    timbre = Timbre.CHORD_STAB,
                    baseFreqHz = midiToHz(rootMidi + 19),
                    amplitude = stabAmp * 0.85,
                    durationSec = 0.13
                )
            )
        }

        // 6. Soaring Anthemic K-Pop Supersaw Lead Melody (on 8th notes across 4-bar chorus!)
        if (step % 2 == 0) {
            val leadIndex = (step / 2) % track.leadOffsets.size
            val offset = track.leadOffsets[leadIndex]
            if (offset >= 0) {
                addVoice(
                    SynthVoice(
                        timbre = Timbre.ANTHEM_LEAD,
                        baseFreqHz = midiToHz(rootMidi + offset),
                        amplitude = if (intensity == 2) 0.145 else 0.125,
                        durationSec = 0.19
                    )
                )
            }
        }

        // 7. Shimmering High-Speed 16th-Note EDM Synth Arp (ramps up in Groove! & Super Star!)
        if (intensity >= 1 || stepInBar % 4 == 0) {
            val arpInterval = track.arpIntervals[stepInBar % track.arpIntervals.size]
            addVoice(
                SynthVoice(
                    timbre = Timbre.SPARKLE_ARP,
                    baseFreqHz = midiToHz(rootMidi + arpInterval + 12),
                    amplitude = if (intensity == 2) 0.075 else 0.052,
                    durationSec = 0.09
                )
            )
        }
    }

    private fun renderBlock(buffer: ShortArray, dt: Double) {
        if (!soundEnabled) {
            buffer.fill(0)
            return
        }

        val active = voices
        val stepDurationSec = 60.0 / bgmBpm / 4.0 // 16th-note step clock

        for (i in buffer.indices) {
            if (bgmPlaying) {
                bgmStepAccumSec += dt
                if (bgmStepAccumSec >= stepDurationSec) {
                    bgmStepAccumSec -= stepDurationSec
                    triggerKpopSequencerStep(bgmStep)
                    bgmStep = (bgmStep + 1) % 64
                }
            }

            if (active.isEmpty()) {
                buffer[i] = 0
                continue
            }

            var mix = 0.0
            for (v in active) {
                val t = v.elapsedSec
                if (t >= v.durationSec) continue
                mix += sampleVoice(v, t)
                v.elapsedSec = t + dt
            }
            val softClipped = tanh(mix * 0.90)
            buffer[i] = (softClipped * Short.MAX_VALUE * 0.88).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }

        var hasFinished = false
        for (v in active) {
            if (v.elapsedSec >= v.durationSec) {
                hasFinished = true
                break
            }
        }
        if (hasFinished) {
            val finished = active.filter { it.elapsedSec >= it.durationSec }
            active.removeAll(finished.toSet())
        }
    }

    private fun sampleVoice(v: SynthVoice, t: Double): Double {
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
                // Punchy festival EDM dance kick with crisp beater click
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
                // Driving K-pop synth bass with snappy pitch transient
                val attack = (t / 0.003).coerceIn(0.0, 1.0)
                val env = attack * exp(-5.6 * norm)
                val f = v.baseFreqHz * (1.0 + 0.04 * exp(-25.0 * norm))
                (0.58 * sin(twoPi * f * t) + 0.26 * sin(twoPi * f * 2.0 * t) +
                    0.11 * sin(twoPi * f * 3.0 * t) + 0.05 * sin(twoPi * f * 4.0 * t)) *
                    env * v.amplitude
            }
            Timbre.ANTHEM_LEAD -> {
                // Soaring detuned K-pop stadium supersaw lead
                val attack = (t / 0.006).coerceIn(0.0, 1.0)
                val env = attack * exp(-3.4 * norm)
                val f = v.baseFreqHz
                val saw1 = fastSaw(f * t)
                val saw2 = fastSaw(f * 1.006 * t)
                val saw3 = fastSaw(f * 0.994 * t)
                ((saw1 + saw2 + saw3) * 0.24 + 0.28 * sin(twoPi * f * t)) * env * v.amplitude
            }
            Timbre.CHORD_STAB -> {
                // Fierce punchy synth-brass chord stab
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
        val frac = phaseCycles - kotlin.math.floor(phaseCycles)
        // Smooth band-limited-ish saw blend (avoids harsh aliasing at 22kHz while sounding bright & fierce)
        val raw = 2.0 * frac - 1.0
        return 0.65 * raw + 0.35 * sin(2.0 * PI * frac)
    }

    private fun nextWhiteNoise(v: SynthVoice): Double {
        var x = v.noiseSeed
        x = x xor (x shl 13)
        x = x xor (x ushr 17)
        x = x xor (x shl 5)
        v.noiseSeed = x
        return (x.toDouble() / Int.MAX_VALUE.toDouble())
    }

    private fun midiToHz(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)
}

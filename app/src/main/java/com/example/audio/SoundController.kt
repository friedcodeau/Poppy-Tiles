package com.example.audio

import com.example.model.SongGenre
import com.example.model.SpeedTier

/**
 * Abstraction for Poppy Tiles audio playback so ViewModels remain rotation-safe
 * and cleanly testable on the JVM without real AudioTrack hardware.
 */
interface SoundController {
    fun start()
    fun setSoundEnabled(enabled: Boolean)
    fun startKpopBgm(
        stageNumber: Int,
        bpm: Float,
        speedTier: SpeedTier = SpeedTier.SLOW,
        resetPattern: Boolean = false
    )
    fun updateKpopBgmDynamic(bpm: Float, speedTier: SpeedTier)
    fun pauseKpopBgm()
    fun stopKpopBgm()
    fun playTileClickPopChime(lane: Int, laneCount: Int, genre: SongGenre)
    fun playEmptyLanePlink(lane: Int)
    fun playMissOops()
    fun playCountdownTick(number: Int)
    fun playEggCrack(crackStage: Int)
    fun playStageClearFanfare()
    fun playEggHatchCelebration(signatureJingle: List<Int>)
    fun playToyJingle(midiNotes: List<Int>)
    fun release()
}

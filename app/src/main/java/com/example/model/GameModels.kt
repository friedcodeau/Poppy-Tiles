package com.example.model

import androidx.compose.ui.graphics.Color

enum class SongGenre {
    NURSERY,
    KPOP
}

enum class ToyCategory {
    CUTE_ANIMAL,
    KPOP_STAR
}

enum class EggPattern {
    STARS,
    POLKA_DOTS,
    HEARTS,
    WAVES,
    RIBBONS,
    RAINBOW_STRIPES,
    GALAXY_SWIRL,
    CONFETTI,
    PRISM_DIAMONDS,
    ROYAL_CROWN
}

enum class SpeedTier {
    SLOW,
    MEDIUM,
    FAST
}

data class NoteEvent(
    val beatOffset: Float,
    val lane: Int,
    val midiPitch: Int,
    val durationBeats: Float = 0.85f
)

data class EggStyle(
    val primaryColor: Color,
    val accentColor: Color,
    val shimmerColor: Color,
    val pattern: EggPattern,
    val eggName: String
)

data class ToyDefinition(
    val id: String,
    val name: String,
    val stageNumber: Int,
    val category: ToyCategory,
    val tagline: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val accentColor: Color,
    val signatureJingle: List<Int>
)

data class StageDefinition(
    val stageNumber: Int,
    val title: String,
    val songSubtitle: String,
    val genre: SongGenre,
    val laneCount: Int,
    val startFallSpeed: Float,   // Normalized screen heights per second at stage start
    val endFallSpeed: Float,     // Normalized screen heights per second near stage finish
    val bpmStart: Float,
    val bpmEnd: Float,
    val themePrimary: Color,
    val themeSecondary: Color,
    val eggStyle: EggStyle,
    val rewardToyId: String,
    val notes: List<NoteEvent>
)

package com.example.data.catalog

import androidx.compose.ui.graphics.Color
import com.example.model.EggPattern
import com.example.model.EggStyle
import com.example.model.NoteEvent
import com.example.model.SongGenre
import com.example.model.StageDefinition

object StageCatalog {

    val stages: List<StageDefinition> = listOf(
        // STAGE 1: Twinkle, Twinkle, Little Star (3 wide lanes, very gentle slow -> mild pickup)
        StageDefinition(
            stageNumber = 1,
            title = "Twinkle Starlight",
            songSubtitle = "Twinkle, Twinkle, Little Star",
            genre = SongGenre.NURSERY,
            laneCount = 3,
            startFallSpeed = 0.25f,
            endFallSpeed = 0.37f,
            bpmStart = 68f,
            bpmEnd = 96f,
            themePrimary = Color(0xFFFF6BA9),
            themeSecondary = Color(0xFFFFD166),
            eggStyle = EggStyle(
                primaryColor = Color(0xFFFFD6E8),
                accentColor = Color(0xFFFFC336),
                shimmerColor = Color(0xFFFFFFFF),
                pattern = EggPattern.STARS,
                eggName = "Starry Pastel Egg"
            ),
            rewardToyId = "mochi_bunny",
            notes = buildChart(
                pitches = listOf(
                    60, 60, 67, 67, 69, 69, 67,
                    65, 65, 64, 64, 62, 62, 60,
                    67, 67, 65, 65, 64, 64, 62,
                    60, 60, 67, 67, 69, 69, 67,
                    65, 65, 64, 64, 62, 62, 60
                ),
                lanePattern = listOf(
                    0, 0, 2, 2, 1, 1, 2,
                    1, 1, 0, 0, 1, 1, 0,
                    2, 2, 1, 1, 0, 0, 1,
                    0, 0, 2, 2, 1, 1, 2,
                    1, 1, 0, 0, 1, 1, 0
                ),
                beatSteps = listOf(
                    1.3f, 1.3f, 1.3f, 1.3f, 1.3f, 1.3f, 2.0f,
                    1.3f, 1.3f, 1.3f, 1.3f, 1.3f, 1.3f, 2.0f,
                    1.2f, 1.2f, 1.2f, 1.2f, 1.2f, 1.2f, 1.9f,
                    1.1f, 1.1f, 1.1f, 1.1f, 1.1f, 1.1f, 1.8f,
                    1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.5f
                )
            )
        ),

        // STAGE 2: Mary Had a Little Lamb + Sunny Bounce (3 lanes)
        StageDefinition(
            stageNumber = 2,
            title = "Happy Farm Bounce",
            songSubtitle = "Mary Had a Little Lamb",
            genre = SongGenre.NURSERY,
            laneCount = 3,
            startFallSpeed = 0.28f,
            endFallSpeed = 0.42f,
            bpmStart = 76f,
            bpmEnd = 108f,
            themePrimary = Color(0xFFFFB703),
            themeSecondary = Color(0xFF42A5FF),
            eggStyle = EggStyle(
                primaryColor = Color(0xFFFFEB99),
                accentColor = Color(0xFFFF8C42),
                shimmerColor = Color(0xFFFFFFFF),
                pattern = EggPattern.POLKA_DOTS,
                eggName = "Sunny Polka Egg"
            ),
            rewardToyId = "boba_corgi",
            notes = buildChart(
                pitches = listOf(
                    64, 62, 60, 62, 64, 64, 64,
                    62, 62, 62, 64, 67, 67,
                    64, 62, 60, 62, 64, 64, 64,
                    64, 62, 62, 64, 62, 60,
                    64, 62, 60, 62, 64, 67, 69, 67, 72
                ),
                lanePattern = listOf(
                    2, 1, 0, 1, 2, 2, 2,
                    1, 1, 1, 2, 0, 0,
                    2, 1, 0, 1, 2, 2, 2,
                    2, 1, 1, 2, 1, 0,
                    0, 1, 2, 1, 0, 1, 2, 1, 2
                ),
                beatSteps = List(35) { index ->
                    when {
                        index % 7 == 6 -> 1.6f
                        index > 24 -> 0.95f
                        else -> 1.15f
                    }
                }
            )
        ),

        // STAGE 3: Bubblegum Pop (Upbeat K-Pop inspired pentatonic hook, 3 lanes)
        StageDefinition(
            stageNumber = 3,
            title = "Bubblegum Pop",
            songSubtitle = "Bouncy K-Pop Synth Hook",
            genre = SongGenre.KPOP,
            laneCount = 3,
            startFallSpeed = 0.31f,
            endFallSpeed = 0.47f,
            bpmStart = 86f,
            bpmEnd = 122f,
            themePrimary = Color(0xFF9366FF),
            themeSecondary = Color(0xFFFF5A8E),
            eggStyle = EggStyle(
                primaryColor = Color(0xFFE5D4FF),
                accentColor = Color(0xFFFF4F8B),
                shimmerColor = Color(0xFFFFE066),
                pattern = EggPattern.HEARTS,
                eggName = "Neon Heart Egg"
            ),
            rewardToyId = "mina_star",
            notes = buildChart(
                pitches = listOf(
                    69, 72, 74, 76, 74, 72, 69, 72,
                    74, 76, 79, 76, 74, 72, 74, 76,
                    79, 79, 76, 74, 72, 74, 76, 79,
                    81, 79, 76, 74, 72, 76, 74, 72,
                    76, 79, 81, 84, 81, 79, 84
                ),
                lanePattern = listOf(
                    0, 1, 2, 1, 0, 1, 2, 1,
                    0, 2, 1, 2, 0, 1, 2, 0,
                    2, 2, 1, 0, 1, 2, 1, 2,
                    0, 2, 1, 0, 1, 2, 1, 0,
                    0, 1, 2, 1, 0, 2, 1
                ),
                beatSteps = List(39) { index ->
                    when {
                        index < 12 -> 1.15f
                        index < 26 -> 1.0f
                        else -> 0.85f
                    }
                }
            )
        ),

        // STAGE 4: Row Your Rainbow Boat (3 lanes, flowing waltz rhythm)
        StageDefinition(
            stageNumber = 4,
            title = "Rainbow Boat",
            songSubtitle = "Row, Row, Row Your Boat",
            genre = SongGenre.NURSERY,
            laneCount = 3,
            startFallSpeed = 0.33f,
            endFallSpeed = 0.50f,
            bpmStart = 88f,
            bpmEnd = 126f,
            themePrimary = Color(0xFF33A1FF),
            themeSecondary = Color(0xFF18C99E),
            eggStyle = EggStyle(
                primaryColor = Color(0xFFC7EEFF),
                accentColor = Color(0xFF18C99E),
                shimmerColor = Color(0xFFFFFFFF),
                pattern = EggPattern.WAVES,
                eggName = "Ocean Swirl Egg"
            ),
            rewardToyId = "puddle_penguin",
            notes = buildChart(
                pitches = listOf(
                    60, 60, 60, 62, 64,
                    64, 62, 64, 65, 67,
                    72, 72, 72, 67, 67, 67, 64, 64, 64, 60, 60, 60,
                    67, 65, 64, 62, 60,
                    60, 64, 67, 72, 67, 64, 60, 64, 67, 72
                ),
                lanePattern = listOf(
                    0, 0, 0, 1, 2,
                    2, 1, 2, 1, 0,
                    2, 2, 2, 1, 1, 1, 0, 0, 0, 1, 1, 1,
                    2, 1, 0, 1, 0,
                    0, 1, 2, 0, 2, 1, 0, 1, 2, 1
                ),
                beatSteps = List(37) { index ->
                    when {
                        index < 10 -> 1.15f
                        index in 10..21 -> 0.9f
                        else -> 0.85f
                    }
                }
            )
        ),

        // STAGE 5: Sugar Rush Dance (Energetic 3-lane K-Pop finale before 4 lanes unlock!)
        StageDefinition(
            stageNumber = 5,
            title = "Sugar Rush Dance",
            songSubtitle = "Candy Synth Dance Party",
            genre = SongGenre.KPOP,
            laneCount = 3,
            startFallSpeed = 0.36f,
            endFallSpeed = 0.54f,
            bpmStart = 96f,
            bpmEnd = 134f,
            themePrimary = Color(0xFF18C99E),
            themeSecondary = Color(0xFF5A67FF),
            eggStyle = EggStyle(
                primaryColor = Color(0xFFC8FCEA),
                accentColor = Color(0xFF7B61FF),
                shimmerColor = Color(0xFFFFD166),
                pattern = EggPattern.RIBBONS,
                eggName = "Glitter Ribbon Egg"
            ),
            rewardToyId = "kai_beat",
            notes = buildChart(
                pitches = listOf(
                    72, 72, 76, 79, 76, 79, 81, 79,
                    74, 74, 77, 81, 79, 76, 74, 72,
                    76, 79, 84, 81, 79, 76, 79, 81,
                    84, 84, 81, 79, 76, 79, 81, 84,
                    79, 81, 84, 86, 84, 81, 79, 84
                ),
                lanePattern = listOf(
                    0, 1, 2, 1, 0, 2, 1, 0,
                    2, 1, 0, 1, 2, 0, 1, 2,
                    0, 2, 1, 0, 2, 1, 2, 0,
                    1, 1, 2, 0, 1, 2, 0, 1,
                    2, 0, 1, 2, 1, 0, 2, 1
                ),
                beatSteps = List(40) { index ->
                    when {
                        index < 12 -> 1.05f
                        index < 26 -> 0.9f
                        else -> 0.78f
                    }
                }
            )
        ),

        // STAGE 6: Wheels on the Melody Bus (FIRST 4-LANE STAGE! Friendly start -> joyful sprint)
        StageDefinition(
            stageNumber = 6,
            title = "Melody Bus Ride",
            songSubtitle = "The Wheels on the Bus",
            genre = SongGenre.NURSERY,
            laneCount = 4,
            startFallSpeed = 0.34f,
            endFallSpeed = 0.52f,
            bpmStart = 92f,
            bpmEnd = 130f,
            themePrimary = Color(0xFFFF8C42),
            themeSecondary = Color(0xFF6BCB77),
            eggStyle = EggStyle(
                primaryColor = Color(0xFFFFE5B4),
                accentColor = Color(0xFF4CC9F0),
                shimmerColor = Color(0xFFFF5A8E),
                pattern = EggPattern.RAINBOW_STRIPES,
                eggName = "Rainbow Stripe Egg"
            ),
            rewardToyId = "bamboo_panda",
            notes = buildChart(
                pitches = listOf(
                    60, 65, 65, 65, 65, 69, 72, 69, 65,
                    67, 64, 60, 72, 69, 65,
                    60, 65, 65, 65, 65, 69, 72, 69, 65,
                    67, 60, 60, 65,
                    69, 72, 69, 65, 67, 69, 72, 74, 72, 69, 65
                ),
                lanePattern = listOf(
                    0, 1, 1, 2, 2, 3, 2, 1, 0,
                    1, 2, 3, 2, 1, 0,
                    0, 1, 2, 3, 2, 1, 3, 2, 1,
                    0, 2, 1, 3,
                    0, 1, 2, 3, 2, 1, 0, 1, 2, 3, 2
                ),
                beatSteps = List(39) { index ->
                    when {
                        index < 12 -> 1.1f
                        index < 25 -> 0.95f
                        else -> 0.8f
                    }
                }
            )
        ),

        // STAGE 7: Starlight Encore (4 lanes, sparkling K-pop chorus)
        StageDefinition(
            stageNumber = 7,
            title = "Starlight Encore",
            songSubtitle = "Sparkling K-Pop Chorus",
            genre = SongGenre.KPOP,
            laneCount = 4,
            startFallSpeed = 0.38f,
            endFallSpeed = 0.58f,
            bpmStart = 102f,
            bpmEnd = 142f,
            themePrimary = Color(0xFFFF758F),
            themeSecondary = Color(0xFFFFD166),
            eggStyle = EggStyle(
                primaryColor = Color(0xFFFFD0DF),
                accentColor = Color(0xFF7B61FF),
                shimmerColor = Color(0xFFFFE066),
                pattern = EggPattern.GALAXY_SWIRL,
                eggName = "Galaxy Shimmer Egg"
            ),
            rewardToyId = "sora_spark",
            notes = buildChart(
                pitches = listOf(
                    76, 79, 81, 83, 81, 79, 76, 79,
                    83, 81, 79, 76, 74, 76, 79, 81,
                    84, 83, 81, 79, 81, 83, 84, 88,
                    86, 84, 83, 81, 79, 81, 83, 84,
                    79, 83, 86, 88, 86, 84, 83, 84, 88, 91
                ),
                lanePattern = listOf(
                    0, 1, 2, 3, 2, 1, 0, 2,
                    3, 2, 1, 0, 1, 2, 3, 1,
                    3, 2, 0, 1, 2, 3, 1, 0,
                    2, 3, 1, 0, 2, 1, 3, 2,
                    0, 1, 2, 3, 2, 1, 0, 2, 3, 1
                ),
                beatSteps = List(42) { index ->
                    when {
                        index < 14 -> 1.0f
                        index < 28 -> 0.85f
                        else -> 0.72f
                    }
                }
            )
        ),

        // STAGE 8: If You're Happy and You Know It (4 lanes, bouncy clap beat!)
        StageDefinition(
            stageNumber = 8,
            title = "Happy Clap Party",
            songSubtitle = "If You're Happy & You Know It",
            genre = SongGenre.NURSERY,
            laneCount = 4,
            startFallSpeed = 0.41f,
            endFallSpeed = 0.62f,
            bpmStart = 108f,
            bpmEnd = 148f,
            themePrimary = Color(0xFFFF5A8E),
            themeSecondary = Color(0xFF4CC9F0),
            eggStyle = EggStyle(
                primaryColor = Color(0xFFFFD8CC),
                accentColor = Color(0xFFFF4F8B),
                shimmerColor = Color(0xFF2CE0B8),
                pattern = EggPattern.CONFETTI,
                eggName = "Berry Confetti Egg"
            ),
            rewardToyId = "peaches_kitty",
            notes = buildChart(
                pitches = listOf(
                    60, 60, 65, 65, 65, 65, 65, 65, 64, 65, 67,
                    60, 60, 67, 67, 67, 67, 67, 67, 65, 67, 69,
                    69, 69, 70, 70, 70, 70, 62, 62, 70, 69, 67, 67,
                    65, 65, 69, 69, 69, 67, 65, 64, 65, 67, 69, 72
                ),
                lanePattern = listOf(
                    0, 0, 1, 2, 1, 2, 3, 2, 1, 2, 3,
                    0, 0, 2, 3, 2, 3, 1, 2, 3, 2, 1,
                    1, 2, 3, 3, 2, 1, 0, 0, 3, 2, 1, 1,
                    0, 1, 2, 3, 2, 1, 0, 1, 2, 3, 2, 3
                ),
                beatSteps = List(46) { index ->
                    when {
                        index < 15 -> 0.95f
                        index < 30 -> 0.82f
                        else -> 0.7f
                    }
                }
            )
        ),

        // STAGE 9: Neon Candy Beat (4 lanes, high-energy K-pop dance break!)
        StageDefinition(
            stageNumber = 9,
            title = "Neon Candy Beat",
            songSubtitle = "Idol Dance Break Remix",
            genre = SongGenre.KPOP,
            laneCount = 4,
            startFallSpeed = 0.44f,
            endFallSpeed = 0.67f,
            bpmStart = 114f,
            bpmEnd = 156f,
            themePrimary = Color(0xFF38A8FF),
            themeSecondary = Color(0xFF9366FF),
            eggStyle = EggStyle(
                primaryColor = Color(0xFFD6EFFF),
                accentColor = Color(0xFF8B5CF6),
                shimmerColor = Color(0xFF2CE0B8),
                pattern = EggPattern.PRISM_DIAMONDS,
                eggName = "Prism Crystal Egg"
            ),
            rewardToyId = "juno_groove",
            notes = buildChart(
                pitches = listOf(
                    72, 76, 79, 84, 79, 76, 74, 77,
                    81, 86, 81, 77, 76, 79, 83, 88,
                    84, 83, 81, 79, 81, 83, 84, 86,
                    88, 86, 84, 81, 79, 81, 84, 88,
                    72, 79, 84, 88, 86, 84, 83, 81,
                    79, 83, 86, 88, 91, 88, 84, 96
                ),
                lanePattern = listOf(
                    0, 1, 2, 3, 2, 1, 0, 2,
                    1, 3, 2, 0, 1, 2, 3, 0,
                    3, 2, 1, 0, 1, 2, 3, 1,
                    2, 0, 3, 1, 2, 3, 0, 2,
                    0, 2, 1, 3, 2, 0, 3, 1,
                    0, 1, 2, 3, 2, 1, 3, 2
                ),
                beatSteps = List(48) { index ->
                    when {
                        index < 16 -> 0.92f
                        index < 32 -> 0.78f
                        else -> 0.66f
                    }
                }
            )
        ),

        // STAGE 10: Grand Pop-Star Finale (4 lanes, celebratory K-pop symphony crescendo!)
        StageDefinition(
            stageNumber = 10,
            title = "Grand Pop Finale",
            songSubtitle = "Superstar Rainbow Encore",
            genre = SongGenre.KPOP,
            laneCount = 4,
            startFallSpeed = 0.47f,
            endFallSpeed = 0.72f,
            bpmStart = 120f,
            bpmEnd = 166f,
            themePrimary = Color(0xFFFF4F8B),
            themeSecondary = Color(0xFFFFB703),
            eggStyle = EggStyle(
                primaryColor = Color(0xFFFFE58F),
                accentColor = Color(0xFFFF4F8B),
                shimmerColor = Color(0xFF9366FF),
                pattern = EggPattern.ROYAL_CROWN,
                eggName = "Royal Crown Egg"
            ),
            rewardToyId = "hana_crown",
            notes = buildChart(
                pitches = listOf(
                    72, 76, 79, 84, 88, 84, 79, 76,
                    74, 77, 81, 86, 89, 86, 81, 77,
                    76, 79, 83, 88, 91, 88, 83, 79,
                    84, 83, 81, 79, 81, 83, 84, 88,
                    79, 81, 83, 84, 86, 88, 89, 91,
                    88, 86, 84, 83, 84, 88, 91, 96,
                    84, 88, 91, 96
                ),
                lanePattern = listOf(
                    0, 1, 2, 3, 2, 1, 0, 1,
                    3, 2, 1, 0, 1, 2, 3, 2,
                    0, 2, 1, 3, 2, 0, 3, 1,
                    3, 2, 1, 0, 2, 3, 1, 0,
                    0, 1, 2, 3, 0, 1, 2, 3,
                    3, 2, 1, 0, 1, 2, 3, 2,
                    0, 1, 2, 3
                ),
                beatSteps = List(52) { index ->
                    when {
                        index < 16 -> 0.88f
                        index < 34 -> 0.74f
                        else -> 0.62f
                    }
                }
            )
        )
    )

    fun byNumber(stageNumber: Int): StageDefinition =
        stages.first { it.stageNumber == stageNumber.coerceIn(1, stages.size) }

    private fun buildChart(
        pitches: List<Int>,
        lanePattern: List<Int>,
        beatSteps: List<Float>
    ): List<NoteEvent> {
        var currentBeat = 1.2f
        return pitches.indices.map { i ->
            val event = NoteEvent(
                beatOffset = currentBeat,
                lane = lanePattern[i % lanePattern.size],
                midiPitch = pitches[i]
            )
            currentBeat += beatSteps[i % beatSteps.size]
            event
        }
    }
}

package com.example.audio

/**
 * 10 unique, high-energy, fast-paced K-pop anthem & dance-break tracks
 * inspired by heroic stadium electro-pop and fizzy bubblegum K-pop hooks.
 * Each track is a 64-step (4-bar, 16th-note) looping arrangement with its own
 * chord progression, catchy lead melody, driving bass, and drum groove.
 */
data class KpopTrackDefinition(
    val stageNumber: Int,
    val baseBpmStart: Float,
    val baseBpmEnd: Float,
    val chordRoots: IntArray,         // 4 chord roots (MIDI), 16 steps each
    val chordThirds: IntArray,        // +3 (minor) or +4 (major) per chord
    val leadOffsets: IntArray,        // 32 eighth-note melody semitone offsets from chord root (-1 = rest)
    val bassPattern: IntArray,        // 16 sixteenth-note bass steps (0 = root, 12 = octave, -1 = rest)
    val kickSteps: Set<Int>,          // Kick positions within each 16-step bar
    val snareSteps: Set<Int>,         // Snare/clap positions within each 16-step bar
    val stabSteps: Set<Int>,          // Synth-brass chord stab positions within each 16-step bar
    val arpIntervals: IntArray        // Sparkling 16th-note high arp intervals
)

object KpopTrackCatalog {

    val tracks: List<KpopTrackDefinition> = listOf(
        // Stage 1: Fizzy bubblegum dance-pop anthem (bright C major bounce)
        KpopTrackDefinition(
            stageNumber = 1,
            baseBpmStart = 136f,
            baseBpmEnd = 154f,
            chordRoots = intArrayOf(48, 55, 57, 53), // C - G - Am - F
            chordThirds = intArrayOf(4, 4, 3, 4),
            leadOffsets = intArrayOf(
                12, 16, 19, -1, 16, 19, 24, 19,
                14, 19, 16, -1, 19, 21, 19, 16,
                12, 15, 19, -1, 19, 22, 19, 15,
                12, 16, 19, 24, 21, 19, 16, 19
            ),
            bassPattern = intArrayOf(0, -1, 12, -1, 0, -1, 12, 0, 0, -1, 12, -1, 0, 12, -1, 12),
            kickSteps = setOf(0, 4, 8, 12, 14),
            snareSteps = setOf(4, 12),
            stabSteps = setOf(0, 6, 10),
            arpIntervals = intArrayOf(12, 16, 19, 24)
        ),

        // Stage 2: Soaring "Golden" heroic stadium K-pop anthem (uplifting G major / Em)
        KpopTrackDefinition(
            stageNumber = 2,
            baseBpmStart = 138f,
            baseBpmEnd = 158f,
            chordRoots = intArrayOf(55, 50, 52, 48), // G - D - Em - C
            chordThirds = intArrayOf(4, 4, 3, 4),
            leadOffsets = intArrayOf(
                19, -1, 21, 24, 19, -1, 16, 19,
                19, 21, 19, 16, 14, -1, 19, 16,
                15, -1, 19, 22, 24, 22, 19, 15,
                16, 19, 24, -1, 26, 24, 19, 24
            ),
            bassPattern = intArrayOf(0, 0, 12, -1, 0, -1, 12, 0, 0, 0, 12, -1, 0, 12, 7, 12),
            kickSteps = setOf(0, 4, 8, 10, 12),
            snareSteps = setOf(4, 12, 15),
            stabSteps = setOf(0, 3, 8, 14),
            arpIntervals = intArrayOf(12, 19, 16, 24)
        ),

        // Stage 3: Fierce "How It's Done" electro-pop hunter drop (Am driving synth brass)
        KpopTrackDefinition(
            stageNumber = 3,
            baseBpmStart = 142f,
            baseBpmEnd = 162f,
            chordRoots = intArrayOf(57, 53, 48, 55), // Am - F - C - G
            chordThirds = intArrayOf(3, 4, 4, 4),
            leadOffsets = intArrayOf(
                12, 12, 15, 19, -1, 15, 14, 12,
                16, -1, 19, 16, 12, 16, 19, 24,
                19, 19, 24, 21, 19, -1, 16, 12,
                19, 16, 14, 19, 21, 19, 24, -1
            ),
            bassPattern = intArrayOf(0, -1, 0, 12, -1, 0, 12, -1, 0, -1, 0, 12, 0, 12, 10, 12),
            kickSteps = setOf(0, 3, 6, 8, 12, 14),
            snareSteps = setOf(4, 12),
            stabSteps = setOf(0, 3, 6, 12),
            arpIntervals = intArrayOf(12, 15, 19, 24)
        ),

        // Stage 4: Sparkling high-speed candy synthwave (F major energetic jump)
        KpopTrackDefinition(
            stageNumber = 4,
            baseBpmStart = 144f,
            baseBpmEnd = 164f,
            chordRoots = intArrayOf(53, 55, 52, 57), // F - G - Em - Am
            chordThirds = intArrayOf(4, 4, 3, 3),
            leadOffsets = intArrayOf(
                16, 19, 24, 19, 16, 14, 16, 19,
                19, 21, 24, -1, 21, 19, 16, 14,
                15, 19, 22, 19, 15, 12, 15, 19,
                19, 22, 24, 22, 19, 15, 19, 24
            ),
            bassPattern = intArrayOf(0, 12, 0, 12, 0, -1, 12, 0, 0, 12, 0, 12, 7, 12, 0, 12),
            kickSteps = setOf(0, 4, 8, 12),
            snareSteps = setOf(4, 12, 14),
            stabSteps = setOf(0, 6, 12),
            arpIntervals = intArrayOf(16, 19, 24, 19)
        ),

        // Stage 5: Energetic idol dance-break showcase (D minor punchy trap-pop)
        KpopTrackDefinition(
            stageNumber = 5,
            baseBpmStart = 146f,
            baseBpmEnd = 168f,
            chordRoots = intArrayOf(50, 58, 53, 57), // Dm - Bb - F - A
            chordThirds = intArrayOf(3, 4, 4, 4),
            leadOffsets = intArrayOf(
                12, 15, 19, 12, 19, 18, 15, 12,
                16, 19, 24, -1, 19, 16, 19, 21,
                16, 19, 24, 21, 19, 16, 12, 16,
                16, 19, 22, 19, 24, 22, 19, 16
            ),
            bassPattern = intArrayOf(0, -1, 12, 0, -1, 0, 12, 7, 0, -1, 12, 0, 12, 10, 7, 12),
            kickSteps = setOf(0, 2, 6, 8, 11, 14),
            snareSteps = setOf(4, 12),
            stabSteps = setOf(0, 2, 8, 10),
            arpIntervals = intArrayOf(12, 17, 19, 24)
        ),

        // Stage 6: 4-Lane Unlock Rainbow Hyper-Pop Anthem (bright Eb / Cm lift)
        KpopTrackDefinition(
            stageNumber = 6,
            baseBpmStart = 148f,
            baseBpmEnd = 170f,
            chordRoots = intArrayOf(51, 58, 48, 56), // Eb - Bb - Cm - Ab
            chordThirds = intArrayOf(4, 4, 3, 4),
            leadOffsets = intArrayOf(
                19, 24, 22, 19, 16, 19, 24, -1,
                16, 19, 21, 19, 16, 12, 16, 19,
                15, 19, 24, 22, 19, 15, 19, 22,
                16, 19, 24, 26, 24, 19, 24, 28
            ),
            bassPattern = intArrayOf(0, 0, 12, 0, 0, 12, 0, 12, 0, 0, 12, 0, 7, 12, 10, 12),
            kickSteps = setOf(0, 4, 8, 12, 15),
            snareSteps = setOf(4, 12),
            stabSteps = setOf(0, 4, 10, 14),
            arpIntervals = intArrayOf(12, 16, 24, 19)
        ),

        // Stage 7: Dramatic Midnight Demon-Hunter Anthem (E minor epic synth chorus)
        KpopTrackDefinition(
            stageNumber = 7,
            baseBpmStart = 152f,
            baseBpmEnd = 172f,
            chordRoots = intArrayOf(52, 48, 55, 59), // Em - C - G - B
            chordThirds = intArrayOf(3, 4, 4, 4),
            leadOffsets = intArrayOf(
                19, 19, 22, 19, 15, 19, 24, 22,
                16, 19, 24, 21, 19, 16, 19, -1,
                19, 21, 24, 26, 24, 21, 19, 16,
                16, 19, 22, 24, 22, 19, 24, -1
            ),
            bassPattern = intArrayOf(0, 12, 0, 7, 0, 12, 0, 12, 0, 12, 0, 7, 12, 10, 12, 14),
            kickSteps = setOf(0, 3, 6, 8, 12, 14),
            snareSteps = setOf(4, 12, 15),
            stabSteps = setOf(0, 3, 8, 11, 14),
            arpIntervals = intArrayOf(12, 15, 19, 22)
        ),

        // Stage 8: High-Octane "Takedown" EDM Rush (F#m fierce stadium dance beat)
        KpopTrackDefinition(
            stageNumber = 8,
            baseBpmStart = 154f,
            baseBpmEnd = 175f,
            chordRoots = intArrayOf(54, 50, 57, 49), // F#m - D - A - C#
            chordThirds = intArrayOf(3, 4, 4, 4),
            leadOffsets = intArrayOf(
                12, 15, 19, 24, 19, 15, 19, 12,
                16, 19, 21, 24, 21, 19, 16, 19,
                19, 24, 21, 19, 16, 19, 24, 28,
                16, 19, 22, 24, 22, 19, 16, 24
            ),
            bassPattern = intArrayOf(0, 0, 12, 0, 12, 0, 12, 7, 0, 0, 12, 0, 12, 7, 10, 12),
            kickSteps = setOf(0, 2, 4, 8, 10, 12, 14),
            snareSteps = setOf(4, 12, 14),
            stabSteps = setOf(0, 2, 6, 10, 14),
            arpIntervals = intArrayOf(12, 19, 15, 24)
        ),

        // Stage 9: Futuristic Prism Overdrive (Bm lightning-fast K-pop EDM drop)
        KpopTrackDefinition(
            stageNumber = 9,
            baseBpmStart = 158f,
            baseBpmEnd = 178f,
            chordRoots = intArrayOf(47, 55, 50, 54), // Bm - G - D - F#
            chordThirds = intArrayOf(3, 4, 4, 4),
            leadOffsets = intArrayOf(
                19, 22, 24, 22, 19, 15, 19, 24,
                16, 19, 24, 28, 24, 21, 19, 16,
                19, 21, 24, 26, 28, 26, 24, 21,
                19, 22, 24, 26, 28, 24, 26, 28
            ),
            bassPattern = intArrayOf(0, 12, 0, 12, 7, 12, 0, 12, 0, 12, 0, 12, 10, 12, 7, 12),
            kickSteps = setOf(0, 3, 4, 8, 11, 12, 14),
            snareSteps = setOf(4, 12, 15),
            stabSteps = setOf(0, 3, 6, 9, 12),
            arpIntervals = intArrayOf(12, 15, 24, 19)
        ),

        // Stage 10: Royal Crown Grand Pop-Star Finale (triumphant festival encore!)
        KpopTrackDefinition(
            stageNumber = 10,
            baseBpmStart = 160f,
            baseBpmEnd = 182f,
            chordRoots = intArrayOf(48, 55, 57, 53), // Epic C - G - Am - F stadium finale
            chordThirds = intArrayOf(4, 4, 3, 4),
            leadOffsets = intArrayOf(
                24, 19, 24, 28, 26, 24, 19, 24,
                21, 19, 24, 26, 28, 26, 24, 21,
                22, 19, 22, 27, 24, 22, 19, 22,
                24, 26, 28, 31, 28, 26, 24, 28
            ),
            bassPattern = intArrayOf(0, 12, 0, 12, 0, 7, 12, 0, 0, 12, 0, 12, 7, 10, 12, 15),
            kickSteps = setOf(0, 2, 4, 8, 10, 12, 14, 15),
            snareSteps = setOf(4, 12, 14),
            stabSteps = setOf(0, 2, 6, 8, 12, 14),
            arpIntervals = intArrayOf(12, 16, 19, 28)
        )
    )

    fun forStage(stageNumber: Int): KpopTrackDefinition =
        tracks[(stageNumber - 1).coerceIn(0, tracks.lastIndex)]
}

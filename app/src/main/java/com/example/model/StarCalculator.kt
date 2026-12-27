package com.example.model

/**
 * Single source of truth for stage star rating calculation shared by
 * GameProgressRepository and StageClearOverlay.
 */
object StarCalculator {
    fun computeStars(notesHit: Int, totalNotes: Int): Int {
        if (totalNotes <= 0) return 3
        val ratio = (notesHit.toFloat() / totalNotes).coerceIn(0f, 1f)
        return when {
            ratio >= 0.85f -> 3
            ratio >= 0.55f -> 2
            else -> 1
        }
    }
}

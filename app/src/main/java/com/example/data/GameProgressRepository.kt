package com.example.data

import com.example.data.catalog.StageCatalog
import com.example.data.local.AppSettingsEntity
import com.example.data.local.CollectedToyEntity
import com.example.data.local.PoppyTilesDao
import com.example.data.local.StageProgressEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameProgressRepository(
    private val dao: PoppyTilesDao
) {
    val stageProgressMap: Flow<Map<Int, StageProgressEntity>> =
        dao.observeStageProgress().map { list ->
            list.associateBy { it.stageNumber }
        }

    val collectedToysMap: Flow<Map<String, CollectedToyEntity>> =
        dao.observeCollectedToys().map { list ->
            list.associateBy { it.toyId }
        }

    val soundEnabled: Flow<Boolean> =
        dao.observeAppSettings().map { it?.soundEnabled ?: true }

    suspend fun ensureInitialized() {
        dao.insertStageProgressIfMissing(
            StageProgressEntity(
                stageNumber = 1,
                isUnlocked = true,
                isCompleted = false,
                starsEarned = 0,
                bestHits = 0
            )
        )
    }

    suspend fun recordStageCompletion(
        stageNumber: Int,
        notesHit: Int,
        totalNotes: Int
    ): Boolean {
        val ratio = if (totalNotes > 0) notesHit.toFloat() / totalNotes else 1f
        val stars = when {
            ratio >= 0.85f -> 3
            ratio >= 0.55f -> 2
            else -> 1
        }
        val existing = dao.getStageProgress(stageNumber)
        val alreadyCompleted = existing?.isCompleted == true
        dao.upsertStageProgress(
            StageProgressEntity(
                stageNumber = stageNumber,
                isUnlocked = true,
                isCompleted = true,
                starsEarned = maxOf(existing?.starsEarned ?: 0, stars),
                bestHits = maxOf(existing?.bestHits ?: 0, notesHit)
            )
        )

        val nextStage = stageNumber + 1
        if (nextStage <= StageCatalog.stages.size) {
            val existingNext = dao.getStageProgress(nextStage)
            if (existingNext == null) {
                dao.upsertStageProgress(
                    StageProgressEntity(
                        stageNumber = nextStage,
                        isUnlocked = true,
                        isCompleted = false,
                        starsEarned = 0,
                        bestHits = 0
                    )
                )
            } else if (!existingNext.isUnlocked) {
                dao.upsertStageProgress(existingNext.copy(isUnlocked = true))
            }
        }
        return alreadyCompleted
    }

    suspend fun recordToyHatched(toyId: String, stageNumber: Int): Boolean {
        val existing = dao.getCollectedToy(toyId)
        return if (existing == null) {
            dao.upsertCollectedToy(
                CollectedToyEntity(
                    toyId = toyId,
                    stageNumber = stageNumber,
                    hatchedAtMillis = System.currentTimeMillis(),
                    timesPlayed = 1
                )
            )
            true // Newly hatched
        } else {
            dao.incrementToyPlays(toyId)
            false // Already collected
        }
    }

    suspend fun recordToyInteraction(toyId: String) {
        dao.incrementToyPlays(toyId)
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        dao.upsertAppSettings(AppSettingsEntity(id = 1, soundEnabled = enabled))
    }
}

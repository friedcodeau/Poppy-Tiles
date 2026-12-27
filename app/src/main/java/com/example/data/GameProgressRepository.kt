package com.example.data

import com.example.data.catalog.StageCatalog
import com.example.data.catalog.ToyCatalog
import com.example.data.local.AppSettingsEntity
import com.example.data.local.CollectedToyEntity
import com.example.data.local.PoppyTilesDao
import com.example.data.local.StageCompletionResult
import com.example.data.local.StageProgressEntity
import com.example.model.StarCalculator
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
    ): StageCompletionResult {
        val stars = StarCalculator.computeStars(notesHit, totalNotes)
        val rewardToyId = ToyCatalog.byStage(stageNumber).id
        return dao.completeStageAndUnlockNext(
            stageNumber = stageNumber,
            notesHit = notesHit,
            starsEarned = stars,
            totalStages = StageCatalog.stages.size,
            rewardToyId = rewardToyId
        )
    }

    suspend fun recordToyHatched(toyId: String, stageNumber: Int): Boolean {
        return dao.recordToyHatchedAtomic(
            toyId = toyId,
            stageNumber = stageNumber,
            nowMillis = System.currentTimeMillis()
        )
    }

    suspend fun recordToyInteraction(toyId: String) {
        dao.incrementToyPlays(toyId)
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        dao.upsertAppSettings(AppSettingsEntity(id = 1, soundEnabled = enabled))
    }
}

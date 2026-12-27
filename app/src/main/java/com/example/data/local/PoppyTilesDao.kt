package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

data class StageCompletionResult(
    val alreadyCollectedToy: Boolean,
    val starsEarned: Int
)

@Dao
interface PoppyTilesDao {
    @Query("SELECT * FROM stage_progress ORDER BY stageNumber ASC")
    fun observeStageProgress(): Flow<List<StageProgressEntity>>

    @Query("SELECT * FROM stage_progress WHERE stageNumber = :stageNumber")
    suspend fun getStageProgress(stageNumber: Int): StageProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStageProgress(progress: StageProgressEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertStageProgressIfMissing(progress: StageProgressEntity)

    @Query("SELECT * FROM collected_toys ORDER BY stageNumber ASC")
    fun observeCollectedToys(): Flow<List<CollectedToyEntity>>

    @Query("SELECT * FROM collected_toys WHERE toyId = :toyId")
    suspend fun getCollectedToy(toyId: String): CollectedToyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCollectedToy(toy: CollectedToyEntity)

    @Query("UPDATE collected_toys SET timesPlayed = timesPlayed + 1 WHERE toyId = :toyId")
    suspend fun incrementToyPlays(toyId: String)

    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun observeAppSettings(): Flow<AppSettingsEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAppSettings(settings: AppSettingsEntity)

    /**
     * Atomically records stage completion, unlocks the next stage if within bounds,
     * and checks directly against Room whether the stage's reward toy was already hatched.
     */
    @Transaction
    suspend fun completeStageAndUnlockNext(
        stageNumber: Int,
        notesHit: Int,
        starsEarned: Int,
        totalStages: Int,
        rewardToyId: String
    ): StageCompletionResult {
        val existing = getStageProgress(stageNumber)
        upsertStageProgress(
            StageProgressEntity(
                stageNumber = stageNumber,
                isUnlocked = true,
                isCompleted = true,
                starsEarned = maxOf(existing?.starsEarned ?: 0, starsEarned),
                bestHits = maxOf(existing?.bestHits ?: 0, notesHit)
            )
        )

        val nextStage = stageNumber + 1
        if (nextStage <= totalStages) {
            val existingNext = getStageProgress(nextStage)
            if (existingNext == null) {
                upsertStageProgress(
                    StageProgressEntity(
                        stageNumber = nextStage,
                        isUnlocked = true,
                        isCompleted = false,
                        starsEarned = 0,
                        bestHits = 0
                    )
                )
            } else if (!existingNext.isUnlocked) {
                upsertStageProgress(existingNext.copy(isUnlocked = true))
            }
        }

        val alreadyCollectedToy = getCollectedToy(rewardToyId) != null
        return StageCompletionResult(
            alreadyCollectedToy = alreadyCollectedToy,
            starsEarned = starsEarned
        )
    }

    @Transaction
    suspend fun recordToyHatchedAtomic(toyId: String, stageNumber: Int, nowMillis: Long): Boolean {
        val existing = getCollectedToy(toyId)
        return if (existing == null) {
            upsertCollectedToy(
                CollectedToyEntity(
                    toyId = toyId,
                    stageNumber = stageNumber,
                    hatchedAtMillis = nowMillis,
                    timesPlayed = 1
                )
            )
            true
        } else {
            incrementToyPlays(toyId)
            false
        }
    }
}

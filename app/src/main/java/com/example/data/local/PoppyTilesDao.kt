package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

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
}

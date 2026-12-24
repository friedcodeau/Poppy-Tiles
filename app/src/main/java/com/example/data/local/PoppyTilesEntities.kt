package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stage_progress")
data class StageProgressEntity(
    @PrimaryKey val stageNumber: Int,
    val isUnlocked: Boolean,
    val isCompleted: Boolean,
    val starsEarned: Int,
    val bestHits: Int
)

@Entity(tableName = "collected_toys")
data class CollectedToyEntity(
    @PrimaryKey val toyId: String,
    val stageNumber: Int,
    val hatchedAtMillis: Long,
    val timesPlayed: Int = 0
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val soundEnabled: Boolean = true
)

package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        StageProgressEntity::class,
        CollectedToyEntity::class,
        AppSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PoppyTilesDatabase : RoomDatabase() {
    abstract fun poppyTilesDao(): PoppyTilesDao

    companion object {
        @Volatile
        private var INSTANCE: PoppyTilesDatabase? = null

        fun getInstance(context: Context): PoppyTilesDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PoppyTilesDatabase::class.java,
                    "poppy_tiles_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

package dev.sebesta.dastlauncher.data.library

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(
    entities = [LaunchHistoryEntity::class],
    version = 1,
    exportSchema = true,
)
internal abstract class LaunchHistoryDatabase : RoomDatabase() {
    abstract fun launchHistoryDao(): LaunchHistoryDao
}

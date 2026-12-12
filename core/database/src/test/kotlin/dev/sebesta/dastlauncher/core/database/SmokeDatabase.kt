package dev.sebesta.dastlauncher.core.database

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(entities = [SmokeEntity::class], version = 1, exportSchema = false)
abstract class SmokeDatabase : RoomDatabase() {
    abstract fun smokeDao(): SmokeDao
}

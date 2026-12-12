package dev.sebesta.dastlauncher.core.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query

@Dao
interface SmokeDao {
    @Insert
    suspend fun insert(entity: SmokeEntity)

    @Query("SELECT * FROM SmokeEntity")
    suspend fun getAll(): List<SmokeEntity>
}

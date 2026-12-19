package dev.sebesta.dastlauncher.data.library

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

/** Rows only, no rules: every validation lives in the codec behind [ModesStore]. */
@Dao
internal interface ModeDao {
    @Query("SELECT * FROM mode ORDER BY position")
    fun observeModes(): Flow<List<ModeEntity>>

    @Query("SELECT * FROM mode_entry ORDER BY modeId, list, position")
    fun observeEntries(): Flow<List<ModeEntryEntity>>

    @Query("SELECT * FROM mode ORDER BY position")
    suspend fun listModes(): List<ModeEntity>

    @Query("SELECT * FROM mode_entry ORDER BY modeId, list, position")
    suspend fun listEntries(): List<ModeEntryEntity>

    @Insert
    suspend fun insertModes(modes: List<ModeEntity>)

    @Insert
    suspend fun insertEntries(entries: List<ModeEntryEntity>)

    @Query("DELETE FROM mode_entry")
    suspend fun deleteAllEntries()

    @Query("DELETE FROM mode")
    suspend fun deleteAllModes()
}

package dev.sebesta.dastlauncher.data.library

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
internal interface ListedShortcutDao {
    @Query("SELECT * FROM listed_shortcut ORDER BY packageName, shortcutId, profile")
    fun observe(): Flow<List<ListedShortcutEntity>>

    @Query("SELECT * FROM listed_shortcut")
    suspend fun list(): List<ListedShortcutEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(row: ListedShortcutEntity): Long

    @Query("DELETE FROM listed_shortcut")
    suspend fun deleteAll(): Int

    @Query("DELETE FROM listed_shortcut WHERE identity = :identity")
    suspend fun delete(identity: String): Int
}

package dev.sebesta.dastlauncher.data.library

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
internal interface LaunchHistoryDao {
    @Query("SELECT * FROM launch_history ORDER BY identity")
    fun observe(): Flow<List<LaunchHistoryEntity>>

    @Query("SELECT * FROM launch_history ORDER BY identity")
    suspend fun list(): List<LaunchHistoryEntity>

    @Query("SELECT * FROM launch_history WHERE identity = :identity")
    suspend fun find(identity: String): LaunchHistoryEntity?

    @Upsert
    suspend fun upsert(entry: LaunchHistoryEntity)

    @Query("DELETE FROM launch_history WHERE identity = :identity")
    suspend fun delete(identity: String)

    @Query("DELETE FROM launch_history WHERE packageName = :packageName AND profile = :profile")
    suspend fun deletePackage(packageName: String, profile: String)

    @Query("DELETE FROM launch_history WHERE identity IN (:identities)")
    suspend fun deleteIdentities(identities: List<String>)

    @Query("DELETE FROM launch_history")
    suspend fun deleteAll()
}

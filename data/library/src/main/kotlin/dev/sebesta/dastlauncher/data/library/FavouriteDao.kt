package dev.sebesta.dastlauncher.data.library

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
internal interface FavouriteDao {
    @Query("SELECT * FROM favourite_slot ORDER BY position")
    fun observe(): Flow<List<FavouriteSlotEntity>>

    @Query("SELECT * FROM favourite_slot ORDER BY position")
    suspend fun list(): List<FavouriteSlotEntity>

    @Insert
    suspend fun insert(slot: FavouriteSlotEntity)

    @Insert
    suspend fun insertAll(slots: List<FavouriteSlotEntity>)

    @Query("DELETE FROM favourite_slot")
    suspend fun deleteAll()
}

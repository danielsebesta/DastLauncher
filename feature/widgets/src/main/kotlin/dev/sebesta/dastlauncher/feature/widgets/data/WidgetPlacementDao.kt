package dev.sebesta.dastlauncher.feature.widgets.data

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
internal interface WidgetPlacementDao {
    @Query("SELECT * FROM widget_placements WHERE surface = :surface AND isPendingConfig = 0 LIMIT 1")
    fun observeCommitted(surface: String): Flow<WidgetPlacementEntity?>

    @Query("SELECT * FROM widget_placements")
    suspend fun list(): List<WidgetPlacementEntity>

    @Query("SELECT * FROM widget_placements WHERE uuid = :uuid")
    suspend fun get(uuid: String): WidgetPlacementEntity?

    @Query("SELECT * FROM widget_placements WHERE surface = :surface AND isPendingConfig = 0")
    suspend fun committed(surface: String): List<WidgetPlacementEntity>

    @Upsert
    suspend fun upsert(entity: WidgetPlacementEntity)

    @Query("UPDATE widget_placements SET heightDp = :heightDp WHERE uuid = :uuid")
    suspend fun updateHeight(uuid: String, heightDp: Int)

    @Query("DELETE FROM widget_placements WHERE uuid = :uuid")
    suspend fun delete(uuid: String)
}

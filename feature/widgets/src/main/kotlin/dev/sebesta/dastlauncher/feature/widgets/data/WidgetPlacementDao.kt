package dev.sebesta.dastlauncher.feature.widgets.data

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
@Suppress("TooManyFunctions")
internal interface WidgetPlacementDao {
    @Query(
        "SELECT * FROM widget_placements WHERE surface = :surface AND hostAppKey IS :hostAppKey " +
            "AND isPendingConfig = 0 ORDER BY sortOrder ASC LIMIT 1",
    )
    fun observeCommitted(surface: String, hostAppKey: String?): Flow<WidgetPlacementEntity?>

    @Query(
        "SELECT * FROM widget_placements WHERE surface = :surface AND hostAppKey IS :hostAppKey " +
            "AND isPendingConfig = 0 ORDER BY sortOrder ASC",
    )
    fun observeCommittedList(surface: String, hostAppKey: String?): Flow<List<WidgetPlacementEntity>>

    @Query("SELECT * FROM widget_placements ORDER BY surface ASC, sortOrder ASC, uuid ASC")
    suspend fun list(): List<WidgetPlacementEntity>

    @Query("SELECT * FROM widget_placements WHERE uuid = :uuid")
    suspend fun get(uuid: String): WidgetPlacementEntity?

    @Query(
        "SELECT * FROM widget_placements WHERE surface = :surface AND hostAppKey IS :hostAppKey " +
            "AND isPendingConfig = 0 ORDER BY sortOrder ASC",
    )
    suspend fun committed(surface: String, hostAppKey: String?): List<WidgetPlacementEntity>

    @Query("SELECT * FROM widget_placements WHERE isPendingConfig = 0 ORDER BY sortOrder ASC, uuid ASC")
    fun observeCommittedAll(): Flow<List<WidgetPlacementEntity>>

    @Query("SELECT * FROM widget_placements WHERE isPendingConfig = 0 ORDER BY sortOrder ASC, uuid ASC")
    suspend fun committedAll(): List<WidgetPlacementEntity>

    @Query(
        "SELECT * FROM widget_placements WHERE hostAppKey IS NOT NULL AND isPendingConfig = 0 " +
            "ORDER BY hostAppKey ASC, sortOrder ASC",
    )
    fun observePopupWidgets(): Flow<List<WidgetPlacementEntity>>

    @Upsert
    suspend fun upsert(entity: WidgetPlacementEntity)

    @Query("UPDATE widget_placements SET appWidgetId = :appWidgetId WHERE uuid = :uuid")
    suspend fun updateAppWidgetId(uuid: String, appWidgetId: Int?)

    @Query("UPDATE widget_placements SET heightDp = :heightDp WHERE uuid = :uuid")
    suspend fun updateHeight(uuid: String, heightDp: Int)

    @Query("UPDATE widget_placements SET fullWidth = :fullWidth WHERE uuid = :uuid")
    suspend fun updateFullWidth(uuid: String, fullWidth: Boolean)

    @Query("UPDATE widget_placements SET fillsScreen = :fillsScreen WHERE uuid = :uuid")
    suspend fun updateFillsScreen(uuid: String, fillsScreen: Boolean)

    @Query("UPDATE widget_placements SET replacesClock = :replacesClock WHERE uuid = :uuid")
    suspend fun updateReplacesClock(uuid: String, replacesClock: Boolean)

    @Query("UPDATE widget_placements SET sortOrder = :sortOrder WHERE uuid = :uuid")
    suspend fun updateSortOrder(uuid: String, sortOrder: Int)

    @Query("DELETE FROM widget_placements WHERE uuid = :uuid")
    suspend fun delete(uuid: String)
}

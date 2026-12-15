package dev.sebesta.dastlauncher.feature.widgets.data

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
internal interface WidgetStackDao {
    @Query("SELECT * FROM widget_stacks ORDER BY surface ASC, sortOrder ASC, stackId ASC")
    fun observeAll(): Flow<List<WidgetStackEntity>>

    @Query("SELECT * FROM widget_stacks ORDER BY surface ASC, sortOrder ASC, stackId ASC")
    suspend fun list(): List<WidgetStackEntity>

    @Query("SELECT * FROM widget_stacks WHERE stackId = :stackId")
    suspend fun get(stackId: String): WidgetStackEntity?

    @Upsert
    suspend fun upsert(entity: WidgetStackEntity)

    @Query("UPDATE widget_stacks SET selectedPage = :page WHERE stackId = :stackId")
    suspend fun updateSelectedPage(stackId: String, page: Int)

    @Query("UPDATE widget_stacks SET sortOrder = :sortOrder WHERE stackId = :stackId")
    suspend fun updateSortOrder(stackId: String, sortOrder: Int)

    @Query("DELETE FROM widget_stacks WHERE stackId = :stackId")
    suspend fun delete(stackId: String)

    @Query("DELETE FROM widget_stacks WHERE surface = :surface")
    suspend fun deleteSurface(surface: String)
}

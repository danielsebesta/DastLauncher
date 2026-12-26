package dev.sebesta.dastlauncher.data.library

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
internal interface CustomisationDao {
    @Query("SELECT * FROM custom_label ORDER BY identity")
    fun observeLabels(): Flow<List<CustomLabelEntity>>

    @Query("SELECT * FROM custom_label")
    suspend fun listLabels(): List<CustomLabelEntity>

    @Query("SELECT * FROM hidden_level ORDER BY identity")
    fun observeHidden(): Flow<List<HiddenLevelEntity>>

    @Query("SELECT * FROM popup_content ORDER BY identity")
    fun observePopupContent(): Flow<List<PopupContentEntity>>

    @Upsert
    suspend fun upsertLabel(label: CustomLabelEntity)

    @Query("DELETE FROM custom_label WHERE identity = :identity")
    suspend fun deleteLabel(identity: String)

    @Upsert
    suspend fun upsertHidden(hidden: HiddenLevelEntity)

    @Query("DELETE FROM hidden_level WHERE identity = :identity")
    suspend fun deleteHidden(identity: String)

    @Upsert
    suspend fun upsertPopupContent(content: PopupContentEntity)

    @Query("DELETE FROM popup_content WHERE identity = :identity")
    suspend fun deletePopupContent(identity: String)
}

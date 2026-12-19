package dev.sebesta.dastlauncher.data.icons.choice

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import kotlinx.coroutines.flow.Flow

interface PerAppIconChoiceRepository {
    val choices: Flow<Map<AppEntryId, PerAppIconChoice>>

    suspend fun setChoice(id: AppEntryId, choice: PerAppIconChoice): Boolean

    suspend fun clearChoice(id: AppEntryId)
}

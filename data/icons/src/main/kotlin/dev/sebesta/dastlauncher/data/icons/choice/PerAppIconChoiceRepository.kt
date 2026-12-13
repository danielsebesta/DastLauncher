package dev.sebesta.dastlauncher.data.icons.choice

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import kotlinx.coroutines.flow.Flow

/** Stored per-entry icon choices (symbol/monogram/pack/platform). The picker UI reads this in lane 19b. */
interface PerAppIconChoiceRepository {
    val choices: Flow<Map<AppEntryId, PerAppIconChoice>>

    suspend fun setChoice(id: AppEntryId, choice: PerAppIconChoice)

    suspend fun clearChoice(id: AppEntryId)
}

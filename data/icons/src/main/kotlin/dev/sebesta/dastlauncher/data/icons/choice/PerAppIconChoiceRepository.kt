package dev.sebesta.dastlauncher.data.icons.choice

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import kotlinx.coroutines.flow.Flow

/** Stored per-entry icon choices (symbol/monogram/pack/platform). The picker UI reads this in lane 19b. */
interface PerAppIconChoiceRepository {
    val choices: Flow<Map<AppEntryId, PerAppIconChoice>>

    /**
     * Stores [choice] for [id]. Answers false when the choice cannot be stored (a symbol outside the bundled
     * catalogue, an unusable monogram), so the picker can say so instead of silently keeping the old icon.
     */
    suspend fun setChoice(id: AppEntryId, choice: PerAppIconChoice): Boolean

    suspend fun clearChoice(id: AppEntryId)
}

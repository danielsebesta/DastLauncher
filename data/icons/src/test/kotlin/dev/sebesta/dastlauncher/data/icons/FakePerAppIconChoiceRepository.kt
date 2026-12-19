package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.choice.PerAppIconChoiceRepository
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** In-memory per-app icon choices for loader tests: empty unless a test stores one. */
internal class FakePerAppIconChoiceRepository : PerAppIconChoiceRepository {
    private val state = MutableStateFlow<Map<AppEntryId, PerAppIconChoice>>(emptyMap())

    override val choices: Flow<Map<AppEntryId, PerAppIconChoice>> = state

    override suspend fun setChoice(id: AppEntryId, choice: PerAppIconChoice): Boolean {
        state.value += id to choice
        return true
    }

    override suspend fun clearChoice(id: AppEntryId) {
        state.value -= id
    }
}

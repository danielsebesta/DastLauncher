package dev.sebesta.dastlauncher.feature.settings.backup.fakes

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.choice.PerAppIconChoiceRepository
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import dev.sebesta.dastlauncher.data.search.preferences.SearchOptionPreferences
import dev.sebesta.dastlauncher.data.usagebreaker.UsageBreakerRepository
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothDeviceOverride
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothGlancePreferences
import dev.sebesta.dastlauncher.feature.glance.bluetooth.MutableBluetoothGlancePreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeSearchOptions : SearchOptionPreferences {
    override val contacts = MutableStateFlow(true)
    override val calculator = MutableStateFlow(true)
    override val emptyFieldSuggestions = MutableStateFlow(true)

    override suspend fun setContacts(enabled: Boolean) {
        contacts.value = enabled
    }

    override suspend fun setCalculator(enabled: Boolean) {
        calculator.value = enabled
    }

    override suspend fun setEmptyFieldSuggestions(enabled: Boolean) {
        emptyFieldSuggestions.value = enabled
    }
}

internal class FakeBluetoothGlance : MutableBluetoothGlancePreferences {
    private val state = MutableStateFlow<BluetoothGlancePreferences>(Snapshot())

    override val changes: StateFlow<BluetoothGlancePreferences> = state
    override val enabled: Boolean get() = state.value.enabled
    override val pinnedAddress: String? get() = state.value.pinnedAddress
    override val overrides: Map<String, BluetoothDeviceOverride> get() = state.value.overrides

    override suspend fun setEnabled(on: Boolean) {
        state.value = Snapshot(on, pinnedAddress, overrides)
    }

    override suspend fun setPinnedAddress(address: String?) {
        state.value = Snapshot(enabled, address, overrides)
    }

    override suspend fun setOverride(address: String, override: BluetoothDeviceOverride) {
        state.value = Snapshot(enabled, pinnedAddress, overrides + (address to override))
    }

    private data class Snapshot(
        override val enabled: Boolean = false,
        override val pinnedAddress: String? = null,
        override val overrides: Map<String, BluetoothDeviceOverride> = emptyMap(),
    ) : BluetoothGlancePreferences
}

internal class FakeUsageBreaker : UsageBreakerRepository {
    override val flaggedApps = MutableStateFlow<Set<AppEntryId>>(emptySet())

    var notLoadedYet: Set<AppEntryId> = emptySet()

    override suspend fun awaitLoaded() {
        if (notLoadedYet.isNotEmpty()) flaggedApps.value = notLoadedYet
        notLoadedYet = emptySet()
    }

    override suspend fun setFlagged(entry: AppEntry, flagged: Boolean) {
        flaggedApps.value = if (flagged) flaggedApps.value + entry.id else flaggedApps.value - entry.id
    }

    override suspend fun replaceFlagged(ids: Set<AppEntryId>) {
        flaggedApps.value = ids
    }
}

internal class FakeIconChoices(
    initial: Map<AppEntryId, PerAppIconChoice> = emptyMap(),
    private val refuse: (AppEntryId) -> Boolean = { false },
) : PerAppIconChoiceRepository {
    val state = MutableStateFlow(initial)

    override val choices: Flow<Map<AppEntryId, PerAppIconChoice>> = state

    override suspend fun setChoice(id: AppEntryId, choice: PerAppIconChoice): Boolean {
        if (refuse(id)) return false
        state.value = if (choice == PerAppIconChoice.Automatic) state.value - id else state.value + (id to choice)
        return true
    }

    override suspend fun clearChoice(id: AppEntryId) {
        state.value = state.value - id
    }
}

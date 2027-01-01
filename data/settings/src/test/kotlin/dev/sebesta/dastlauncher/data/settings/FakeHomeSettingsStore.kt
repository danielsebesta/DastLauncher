package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.datastore.HomeSettingsStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import dev.sebesta.dastlauncher.core.datastore.HomeSettings as StoredHomeSettings

internal class FakeHomeSettingsStore(initial: StoredHomeSettings = StoredHomeSettings()) : HomeSettingsStore {
    val stored = MutableStateFlow(initial)
    val dimWrites = mutableListOf<Int>()

    override val settings: Flow<StoredHomeSettings> = stored

    override suspend fun setShowAlphabetOnHome(show: Boolean) {
        stored.value = stored.value.copy(showAlphabetOnHome = show)
    }

    override suspend fun setHomeDimPercent(percent: Int) {
        dimWrites += percent
        stored.value = stored.value.copy(homeDimPercent = percent)
    }
}

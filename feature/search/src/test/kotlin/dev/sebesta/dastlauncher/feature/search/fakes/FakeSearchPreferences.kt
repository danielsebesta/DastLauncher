package dev.sebesta.dastlauncher.feature.search.fakes

import dev.sebesta.dastlauncher.data.search.preferences.SearchPreferences
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakeSearchPreferences(autoLaunch: Boolean = false) : SearchPreferences {
    override val autoLaunch = MutableStateFlow(autoLaunch)

    override suspend fun setAutoLaunch(enabled: Boolean) {
        autoLaunch.value = enabled
    }
}

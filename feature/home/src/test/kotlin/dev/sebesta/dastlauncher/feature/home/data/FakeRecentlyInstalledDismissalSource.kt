package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.feature.home.recentlyinstalled.RecentlyInstalledKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeRecentlyInstalledDismissalSource : RecentlyInstalledDismissalSource {
    private val stored = MutableStateFlow<Set<RecentlyInstalledKey>>(emptySet())

    override val dismissed: StateFlow<Set<RecentlyInstalledKey>> = stored

    override suspend fun dismiss(key: RecentlyInstalledKey) {
        stored.value += key
    }
}

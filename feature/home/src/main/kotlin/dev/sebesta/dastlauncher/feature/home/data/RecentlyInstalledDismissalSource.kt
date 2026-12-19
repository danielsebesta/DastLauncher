package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.feature.home.recentlyinstalled.RecentlyInstalledKey
import kotlinx.coroutines.flow.Flow

internal interface RecentlyInstalledDismissalSource {
    val dismissed: Flow<Set<RecentlyInstalledKey>>

    suspend fun dismiss(key: RecentlyInstalledKey)
}

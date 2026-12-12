package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.feature.home.recentlyinstalled.RecentlyInstalledKey
import kotlinx.coroutines.flow.Flow

/**
 * The installs the user dismissed from the recently installed card. Only identities and install moments are
 * stored: what an entry is called, and whether it still exists, is the app index's to say.
 */
internal interface RecentlyInstalledDismissalSource {
    val dismissed: Flow<Set<RecentlyInstalledKey>>

    suspend fun dismiss(key: RecentlyInstalledKey)
}

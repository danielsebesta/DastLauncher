package dev.sebesta.dastlauncher.feature.home.recentlyinstalled

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId

/**
 * One install of one entry: who it is, and when that install happened. Keying a dismissal by the install moment
 * means reinstalling the app (the same identity, a new first-install time) can be shown again.
 */
internal data class RecentlyInstalledKey(
    val id: AppEntryId,
    val firstInstallTimeMillis: Long,
) {
    companion object {
        fun of(entry: AppEntry) = RecentlyInstalledKey(entry.id, entry.firstInstallTimeMillis)
    }
}

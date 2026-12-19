package dev.sebesta.dastlauncher.feature.home.recentlyinstalled

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId

internal data class RecentlyInstalledKey(
    val id: AppEntryId,
    val firstInstallTimeMillis: Long,
) {
    companion object {
        fun of(entry: AppEntry) = RecentlyInstalledKey(entry.id, entry.firstInstallTimeMillis)
    }
}

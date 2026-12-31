package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.core.model.AppEntry
import java.util.concurrent.TimeUnit

internal const val RECENTLY_INSTALLED_MAX = 3

internal val RECENTLY_INSTALLED_WINDOW_MILLIS: Long = TimeUnit.DAYS.toMillis(7)

internal class RecentlyInstalledApps(private val nowMillis: () -> Long = System::currentTimeMillis) {
    fun from(offered: List<AppEntry>, activity: AppActivity): List<AppEntry> {
        val now = nowMillis()
        return offered
            .filter { it.isRecentInstall(now) && activity.lastOpenedMillis(it) == null }
            .sortedByDescending { it.firstInstallTimeMillis }
            .take(RECENTLY_INSTALLED_MAX)
    }

    private fun AppEntry.isRecentInstall(now: Long): Boolean =
        !isSelf &&
            !isSystemApp &&
            firstInstallTimeMillis > 0 &&
            now - firstInstallTimeMillis in 0 until RECENTLY_INSTALLED_WINDOW_MILLIS
}

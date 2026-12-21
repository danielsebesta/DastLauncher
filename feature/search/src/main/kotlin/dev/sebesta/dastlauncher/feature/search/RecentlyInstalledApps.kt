package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.isModeHidden
import dev.sebesta.dastlauncher.core.model.modeHiddenExtra
import java.util.concurrent.TimeUnit

internal const val RECENTLY_INSTALLED_MAX = 6

internal val RECENTLY_INSTALLED_WINDOW_MILLIS: Long = TimeUnit.DAYS.toMillis(21)

internal class RecentlyInstalledApps(private val nowMillis: () -> Long = System::currentTimeMillis) {
    fun from(index: AppIndex, mode: LauncherMode? = null): List<AppEntry> {
        val now = nowMillis()
        val extra = modeHiddenExtra(index.entries, mode)
        return index.entries
            .filter { it.isRecentInstall(now) && !it.isModeHidden(extra) }
            .sortedByDescending { it.firstInstallTimeMillis }
            .take(RECENTLY_INSTALLED_MAX)
    }

    private fun AppEntry.isRecentInstall(now: Long): Boolean =
        profileKind != ProfileKind.Private &&
            !isSelf &&
            !isSystemApp &&
            hiddenLevel == HiddenLevel.Shown &&
            !isSuspended &&
            !isProfilePaused &&
            firstInstallTimeMillis > 0 &&
            now - firstInstallTimeMillis in 0 until RECENTLY_INSTALLED_WINDOW_MILLIS
}

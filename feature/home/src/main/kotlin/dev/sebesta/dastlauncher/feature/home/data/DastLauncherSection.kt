package dev.sebesta.dastlauncher.feature.home.data

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntry

internal const val DASTLAUNCHER_SECTION_KEY = "dastlauncher"

internal const val DASTLAUNCHER_SECTION_RECENT_MAX = 5

@Immutable
data class DastLauncherSection(
    val recentApps: List<AppEntry>,
) {
    val itemCount: Int
        get() = if (recentApps.isEmpty()) 0 else 2 + recentApps.size
}

internal fun dastLauncherSection(eligibleRecentApps: List<AppEntry>): DastLauncherSection = DastLauncherSection(
    recentApps = eligibleRecentApps.filterNot { it.isSelf }.take(DASTLAUNCHER_SECTION_RECENT_MAX),
)

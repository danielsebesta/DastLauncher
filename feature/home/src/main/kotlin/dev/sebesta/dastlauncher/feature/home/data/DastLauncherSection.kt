package dev.sebesta.dastlauncher.feature.home.data

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.AppEntry

/** Lazy-column key prefix of the synthetic "DastLauncher" section at the end of the app list. */
internal const val DASTLAUNCHER_SECTION_KEY = "dastlauncher"

/** The most recently installed apps the section lists as rows, newest first. */
internal const val DASTLAUNCHER_SECTION_RECENT_MAX = 5

/**
 * The synthetic "DastLauncher" section at the very end of the app list, after the last letter section (after "#"
 * when there is one): a compact second entry point to the recently installed apps. It is not drawn while there are
 * none. Assembled only in home, like the terminal Settings section; never an app-index entry, so it stays out of
 * search, backup and favourites.
 *
 * @property recentApps the recently installed apps shown as rows, newest first, at most
 *   [DASTLAUNCHER_SECTION_RECENT_MAX]. DastLauncher's own entry never qualifies.
 */
@Immutable
data class DastLauncherSection(
    val recentApps: List<AppEntry>,
) {
    /** How many lazy-column items the section takes: none without recent rows, else header, caption and the rows. */
    val itemCount: Int
        get() = if (recentApps.isEmpty()) 0 else 2 + recentApps.size
}

/**
 * Builds the section from the eligible recently installed apps (the same window the card above the favourites
 * uses): DastLauncher's own entry is dropped, the list stays newest first, and at most
 * [DASTLAUNCHER_SECTION_RECENT_MAX] rows are kept.
 */
internal fun dastLauncherSection(eligibleRecentApps: List<AppEntry>): DastLauncherSection = DastLauncherSection(
    recentApps = eligibleRecentApps.filterNot { it.isSelf }.take(DASTLAUNCHER_SECTION_RECENT_MAX),
)

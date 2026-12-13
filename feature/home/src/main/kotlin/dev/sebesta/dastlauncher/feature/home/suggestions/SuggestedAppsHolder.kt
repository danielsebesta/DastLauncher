package dev.sebesta.dastlauncher.feature.home.suggestions

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.libraryKey
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.LaunchHistory
import dev.sebesta.dastlauncher.data.library.LaunchHistoryEntry
import dev.sebesta.dastlauncher.feature.home.data.SuggestionDismissalSource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Home's launch history and suggestion dismissals in one place (parity H5 and L6): the history ranks the
 * suggestions and scores the apps inside each letter, and a dismissal is remembered under the library key the
 * history uses. Private entries are refused here as everywhere: nothing about them is ever written.
 */
@Singleton
internal class SuggestedAppsHolder @Inject constructor(
    history: LaunchHistory,
    private val dismissals: SuggestionDismissalSource,
) {

    /** Every recorded app, highest decayed score first. */
    val rankedHistory: Flow<List<LaunchHistoryEntry>> = history.ranked()

    /** The suggestions the user dismissed, as stored. */
    val dismissed: Flow<Set<AppKey>> get() = dismissals.dismissed

    suspend fun dismiss(entry: AppEntry) {
        if (entry.profileKind == ProfileKind.Private) return
        dismissals.dismiss(entry.libraryKey())
    }
}

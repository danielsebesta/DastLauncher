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

@Singleton
internal class SuggestedAppsHolder @Inject constructor(
    history: LaunchHistory,
    private val dismissals: SuggestionDismissalSource,
) {
    val rankedHistory: Flow<List<LaunchHistoryEntry>> = history.ranked()

    val dismissed: Flow<Set<AppKey>> get() = dismissals.dismissed

    suspend fun dismiss(entry: AppEntry): Boolean {
        if (entry.profileKind == ProfileKind.Private) return false
        dismissals.dismiss(entry.libraryKey())
        return true
    }

    suspend fun restore(key: AppKey) = dismissals.restore(key)
}

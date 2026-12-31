package dev.sebesta.dastlauncher.feature.search

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.feature.search.model.SearchBlock
import dev.sebesta.dastlauncher.feature.search.model.SearchRow

@Immutable
internal sealed interface SearchBody {
    data class Idle(
        val suggestions: List<SearchRow.App> = emptyList(),
        val recentlyInstalled: List<SearchRow.App> = emptyList(),
        val recentlyOpened: List<SearchRow.App> = emptyList(),
    ) : SearchBody {
        val isEmpty: Boolean get() = suggestions.isEmpty() && recentlyInstalled.isEmpty() && recentlyOpened.isEmpty()
    }

    data class Results(val blocks: List<SearchBlock>, val appsLoading: Boolean = false) : SearchBody

    data object NoResults : SearchBody
}

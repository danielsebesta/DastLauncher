package dev.sebesta.dastlauncher.feature.search.ui

import dev.sebesta.dastlauncher.feature.search.SearchBody
import dev.sebesta.dastlauncher.feature.search.SearchUiState

internal enum class SearchBodyPhase(val isAnswer: Boolean) {
    IdleEmpty(isAnswer = false),
    IdleSuggestions(isAnswer = false),
    Loading(isAnswer = false),
    Results(isAnswer = true),
    NoResults(isAnswer = true),
}

internal fun SearchUiState.bodyPhase(): SearchBodyPhase = when (val current = body) {
    is SearchBody.Idle -> {
        if (current.suggestions.isEmpty() && current.recentlyInstalled.isEmpty()) {
            SearchBodyPhase.IdleEmpty
        } else {
            SearchBodyPhase.IdleSuggestions
        }
    }

    is SearchBody.Results -> {
        if (current.appsLoading && current.blocks.isEmpty()) SearchBodyPhase.Loading else SearchBodyPhase.Results
    }

    SearchBody.NoResults -> SearchBodyPhase.NoResults
}

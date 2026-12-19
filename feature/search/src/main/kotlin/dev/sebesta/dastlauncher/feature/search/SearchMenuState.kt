package dev.sebesta.dastlauncher.feature.search

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.data.search.typed.WebEngine

@Immutable
internal data class SearchMenuState(
    val engineId: String = WebEngine.Default.id,
    val contacts: Boolean = true,
    val suggestions: Boolean = true,
    val calculator: Boolean = true,
    val swipeUpToSearch: Boolean = true,
    val acknowledgedEngineIds: Set<String> = emptySet(),
)

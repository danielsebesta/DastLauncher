package dev.sebesta.dastlauncher.feature.search

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.data.search.typed.WebEngine

/**
 * The search options the field menu shows. Defaults match the spec: contacts, calculator and empty-field suggestions
 * on, DuckDuckGo chosen, swipe up opens search, and no engine has been allowed to receive text yet.
 */
@Immutable
internal data class SearchMenuState(
    val engineId: String = WebEngine.Default.id,
    val contacts: Boolean = true,
    val suggestions: Boolean = true,
    val calculator: Boolean = true,
    val swipeUpToSearch: Boolean = true,
    val acknowledgedEngineIds: Set<String> = emptySet(),
)

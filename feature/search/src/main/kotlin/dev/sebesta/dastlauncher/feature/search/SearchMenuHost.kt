package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.data.search.WebEngineRepository
import dev.sebesta.dastlauncher.data.search.WebPrivacyAcknowledgements
import dev.sebesta.dastlauncher.data.search.preferences.SearchOptionPreferences
import dev.sebesta.dastlauncher.data.search.preferences.SearchPreferences
import dev.sebesta.dastlauncher.feature.search.data.SwipeUpSearch
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * The field menu's settings. Each write goes to the store that already owns that option: search options, the web
 * engine, its per-engine privacy acknowledgement, and the swipe-up gesture.
 */
internal class SearchMenuHost @Inject constructor(
    val preferences: SearchPreferences,
    private val options: SearchOptionPreferences,
    private val engines: WebEngineRepository,
    private val privacy: WebPrivacyAcknowledgements,
    private val swipeUp: SwipeUpSearch,
) {
    fun state(scope: CoroutineScope): StateFlow<SearchMenuState> {
        val flags = combine(
            options.contacts,
            options.calculator,
            options.emptyFieldSuggestions,
            swipeUp.opensSearch,
        ) { contacts, calculator, suggestions, swipeUpOn ->
            OptionFlags(contacts, calculator, suggestions, swipeUpOn)
        }
        return combine(engines.engine, privacy.acknowledgedIds, flags) { engine, acknowledged, optionFlags ->
            SearchMenuState(
                engineId = engine.id,
                contacts = optionFlags.contacts,
                suggestions = optionFlags.suggestions,
                calculator = optionFlags.calculator,
                swipeUpToSearch = optionFlags.swipeUpOn,
                acknowledgedEngineIds = acknowledged,
            )
        }.stateIn(scope, SharingStarted.Eagerly, SearchMenuState())
    }

    suspend fun apply(event: SearchEvent.MenuChange) {
        when (event) {
            is SearchEvent.MenuChange.Contacts -> options.setContacts(event.on)
            is SearchEvent.MenuChange.Calculator -> options.setCalculator(event.on)
            is SearchEvent.MenuChange.Suggestions -> options.setEmptyFieldSuggestions(event.on)
            is SearchEvent.MenuChange.SwipeUp -> swipeUp.setOpensSearch(event.on)
            is SearchEvent.MenuChange.Engine -> engines.select(event.id)
        }
    }

    suspend fun acknowledge(engineId: String) = privacy.acknowledge(engineId)

    private data class OptionFlags(
        val contacts: Boolean,
        val calculator: Boolean,
        val suggestions: Boolean,
        val swipeUpOn: Boolean,
    )
}

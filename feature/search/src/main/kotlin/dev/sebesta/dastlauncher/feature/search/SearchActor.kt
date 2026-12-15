package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.data.search.SearchResult
import dev.sebesta.dastlauncher.data.usage.UsageStore
import dev.sebesta.dastlauncher.feature.search.data.PrivateSpaceSearchOpener
import dev.sebesta.dastlauncher.feature.search.model.SearchMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * What a tap, Enter or the best match does with the outside world: opens rows and chips through [SearchOpener],
 * records the opening, and asks the screen to close when something opened (rules 6 and 23).
 */
internal class SearchActor(
    private val opener: SearchOpener,
    private val privateSpaceOpener: PrivateSpaceSearchOpener,
    private val usage: UsageStore,
    private val scope: CoroutineScope,
    private val onOpened: () -> Unit,
    private val onMessage: (SearchMessage?) -> Unit,
) {
    /** A tapped row or chip. */
    fun onActed(event: SearchEvent.Acted) {
        when (event) {
            is SearchEvent.AppClicked -> act(opener.openApp(event.app.appId, event.app.label))

            is SearchEvent.ContactClicked -> act(
                opener.openContact(event.contact.lookupUri, event.contact.usageKey),
            )

            is SearchEvent.ShortcutClicked -> act(
                opener.openShortcut(event.shortcut.shortcutId, event.shortcut.usageKey),
            )

            is SearchEvent.SettingsClicked ->
                act(opener.openSettings(event.settings.id, event.settings.usageKey))

            is SearchEvent.SystemSettingClicked ->
                act(opener.openSettings(event.setting.id, event.setting.usageKey))

            is SearchEvent.PrivateSpaceClicked ->
                act(privateSpaceOpener.open(event.row.id) ?: SearchOutcome.Kept(SearchMessage.NothingCanOpen))

            is SearchEvent.ChipClicked -> act(opener.run(event.chip))

            is SearchEvent.ResultCopied -> act(opener.copy(event.text))

            is SearchEvent.StoreSearchClicked -> act(opener.openStore(event.text))
        }
    }

    /** Enter or the best match opens the result, a web result through the engine's chip address (rule 58). */
    fun openBest(result: SearchResult, text: String) = act(opener.open(result, text))

    /** A row or chip that opened closes search; one that did not keeps it open and says why (rules 6 and section 3). */
    private fun act(outcome: SearchOutcome) {
        when (outcome) {
            is SearchOutcome.Opened -> {
                outcome.usageKey?.let { key -> scope.launch { usage.recordOpen(key) } }
                onOpened()
            }

            is SearchOutcome.Kept -> onMessage(outcome.message)
        }
    }
}

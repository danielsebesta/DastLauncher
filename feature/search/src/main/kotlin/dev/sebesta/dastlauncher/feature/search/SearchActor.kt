package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.data.search.SearchResult
import dev.sebesta.dastlauncher.data.usage.UsageStore
import dev.sebesta.dastlauncher.feature.search.data.PrivateSpaceSearchOpener
import dev.sebesta.dastlauncher.feature.search.model.SearchMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class SearchActor(
    private val opener: SearchOpener,
    private val privateSpaceOpener: PrivateSpaceSearchOpener,
    private val usage: UsageStore,
    private val scope: CoroutineScope,
    private val onOpened: () -> Unit,
    private val onMessage: (SearchMessage?) -> Unit,
) {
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

    fun openBest(result: SearchResult, text: String) = act(opener.open(result, text))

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

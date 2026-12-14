package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.feature.search.model.ActionChip
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Decides whether a web hand-off may leave the device. The first time an engine or a bang would receive the text,
 * search asks, and the note names that site. The none engine never sends and never asks. A bang is not that
 * engine: the user typed it, so it asks once and then sends, even while none is selected.
 */
internal class SearchWebGate(
    private val menu: SearchMenuHost,
    private val acknowledgedIds: () -> Set<String>,
    private val scope: CoroutineScope,
    private val onPrompt: (WebPrivacyPrompt?) -> Unit,
    private val send: (ActionChip.Web) -> Unit,
) {
    private var pending: WebPrivacyPrompt? = null

    /** True when [event] was a web hand-off or a field-menu change. */
    fun onEvent(event: SearchEvent): Boolean = when (event) {
        is SearchEvent.ChipClicked -> openChip(event)

        is SearchEvent.MenuChange -> {
            scope.launch { menu.apply(event) }
            true
        }

        SearchEvent.PrivacyNoteConfirmed -> {
            confirm()
            true
        }

        SearchEvent.PrivacyNoteDismissed -> {
            dismiss()
            true
        }

        else -> false
    }

    /** Enter on a web result. [sendNow] runs only when this engine is already allowed. */
    fun openResult(engineId: String, text: String, url: String?, sendNow: () -> Unit) {
        when (webHandoff(engineId, acknowledgedIds())) {
            WebHandoff.Never -> Unit
            WebHandoff.Send -> sendNow()
            WebHandoff.Ask -> ask(engineId, text, url)
        }
    }

    private fun openChip(event: SearchEvent.ChipClicked): Boolean {
        val chip = event.chip as? ActionChip.Web ?: return false
        openResult(chip.engineId, chip.text, chip.url) { send(chip) }
        return true
    }

    private fun ask(engineId: String, text: String, url: String?) {
        val note = WebPrivacyPrompt(engineId, text, url)
        pending = note
        onPrompt(note)
    }

    private fun confirm() {
        val note = pending ?: return
        pending = null
        onPrompt(null)
        val name = webTargetName(note.engineId) ?: return
        scope.launch {
            menu.acknowledge(note.engineId)
            send(ActionChip.Web(note.engineId, name, note.text, note.url))
        }
    }

    private fun dismiss() {
        pending = null
        onPrompt(null)
    }
}

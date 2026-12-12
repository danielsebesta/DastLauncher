package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.feature.search.model.ActionChip
import dev.sebesta.dastlauncher.feature.search.model.SearchBanner
import dev.sebesta.dastlauncher.feature.search.model.SearchRow

internal sealed interface SearchEvent {
    /** The text changed, composing text included; every change starts a new run (rule 33). */
    data class TextChanged(val text: String) : SearchEvent

    /** Enter or the keyboard's action key: opens the best match, waiting for it if it is not decided yet. */
    data object EnterPressed : SearchEvent

    data object CloseRequested : SearchEvent

    /** The screen has closed; search forgets the request. */
    data object CloseHandled : SearchEvent

    data class AppClicked(val app: SearchRow.App) : SearchEvent

    /** A calculator or converter row was tapped; [text] is what it copies. */
    data class ResultCopied(val text: String) : SearchEvent

    data class ChipClicked(val chip: ActionChip) : SearchEvent

    /** [source] is null for "All". */
    data class FilterSelected(val source: SearchSource?) : SearchEvent

    data class BannerConfirmed(val banner: SearchBanner) : SearchEvent

    data class BannerDismissed(val banner: SearchBanner) : SearchEvent

    data object MessageShown : SearchEvent
}

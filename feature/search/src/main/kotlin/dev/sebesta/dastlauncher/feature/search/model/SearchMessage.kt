package dev.sebesta.dastlauncher.feature.search.model

import androidx.compose.runtime.Immutable

/** What the snackbar says. Search stays open for every one of them (rule 6). */
@Immutable
internal sealed interface SearchMessage {
    data class AppUnavailable(val label: String) : SearchMessage

    /** No app can open a typed value or a web search. */
    data object NothingCanOpen : SearchMessage

    /** Shown only where the system gives no confirmation of its own, before Android 13 (rule 54). */
    data object Copied : SearchMessage
}

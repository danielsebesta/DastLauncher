package dev.sebesta.dastlauncher.feature.search.model

import androidx.compose.runtime.Immutable

@Immutable
internal sealed interface SearchMessage {
    data class AppUnavailable(val label: String) : SearchMessage

    data object NothingCanOpen : SearchMessage

    data object Copied : SearchMessage
}

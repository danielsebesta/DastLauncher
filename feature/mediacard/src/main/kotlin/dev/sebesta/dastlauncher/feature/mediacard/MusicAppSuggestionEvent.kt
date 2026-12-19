package dev.sebesta.dastlauncher.feature.mediacard

sealed interface MusicAppSuggestionEvent {
    data class Open(val packageName: String) : MusicAppSuggestionEvent

    data object Dismiss : MusicAppSuggestionEvent
}

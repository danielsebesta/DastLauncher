package dev.sebesta.dastlauncher.feature.mediacard

/** User actions on the headphone music-app suggestion (parity row M3). */
sealed interface MusicAppSuggestionEvent {
    /** "Open": launch the suggested app. */
    data class Open(val packageName: String) : MusicAppSuggestionEvent

    /** "Not now" or the close icon: dismiss the suggestion for this connection. */
    data object Dismiss : MusicAppSuggestionEvent
}

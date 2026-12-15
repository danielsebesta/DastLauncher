package dev.sebesta.dastlauncher.pin

/** What the confirmation screen can ask for. Back, Home and a tap on the scrim all count as [Cancel]. */
sealed interface PinRequestUiEvent {
    /** The user chose "Add": accept the request, then append the shortcut to favourites or place the widget. */
    data object Add : PinRequestUiEvent

    /** Refused: nothing is stored and the requesting app is told nothing (app-popup rule 48). */
    data object Cancel : PinRequestUiEvent

    /** The sheet has said its piece and the screen is done. */
    data object Close : PinRequestUiEvent
}

package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

/** What the user did on a setup card. */
internal sealed interface SetupCardsEvent {
    /** The card's dismiss action: it leaves the list and stays dismissed. */
    data class Dismissed(val card: SetupCard) : SetupCardsEvent

    /** The card's action: the host opens settings; the card itself stays until dismissed. */
    data class OpenRequested(val card: SetupCard) : SetupCardsEvent
}

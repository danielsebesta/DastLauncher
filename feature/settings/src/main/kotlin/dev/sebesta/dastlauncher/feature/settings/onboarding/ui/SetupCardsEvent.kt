package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

internal sealed interface SetupCardsEvent {
    data class Dismissed(val card: SetupCard) : SetupCardsEvent

    data class OpenRequested(val card: SetupCard) : SetupCardsEvent
}

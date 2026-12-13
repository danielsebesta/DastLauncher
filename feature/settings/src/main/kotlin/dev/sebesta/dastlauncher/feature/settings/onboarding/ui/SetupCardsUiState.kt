package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.runtime.Immutable

/** The setup cards still showing: every [SetupCard] the user has not dismissed, in display order. */
@Immutable
internal data class SetupCardsUiState(
    val cards: List<SetupCard> = SetupCard.entries,
)

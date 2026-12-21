package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.runtime.Immutable

@Immutable
internal data class SetupCardsUiState(
    val cards: List<SetupCard> = emptyList(),
    val loaded: Boolean = false,
)

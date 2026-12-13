package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.InlineBanner
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.R

/**
 * The first-run setup cards for the home leading slot: customisation, features and the accessibility note.
 * Each card opens settings or dismisses itself for good; dismissed cards are not in [state] at all.
 */
@Composable
internal fun SetupCardsScreen(
    state: SetupCardsUiState,
    onEvent: (SetupCardsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        state.cards.forEach { card ->
            // A translucent surface behind the transparent banner (maintainer polish, 2026-12-13): the
            // wallpaper-only card with its thin outline read poorly over bright wallpaper areas.
            Box(
                Modifier.background(
                    MaterialTheme.colorScheme.surfaceContainer.copy(alpha = SETUP_CARD_ALPHA),
                    MaterialTheme.shapes.medium,
                ),
            ) {
                InlineBanner(
                    title = stringResource(card.titleRes()),
                    message = stringResource(card.messageRes()),
                    confirmLabel = stringResource(R.string.onboarding_setup_card_open_settings),
                    onConfirm = { onEvent(SetupCardsEvent.OpenRequested(card)) },
                    dismissLabel = stringResource(R.string.onboarding_setup_card_dismiss),
                    onDismiss = { onEvent(SetupCardsEvent.Dismissed(card)) },
                    backdrop = Backdrop.Wallpaper,
                )
            }
        }
    }
}

private fun SetupCard.titleRes(): Int = when (this) {
    SetupCard.Customisation -> R.string.onboarding_setup_card_customisation_title
    SetupCard.Features -> R.string.onboarding_setup_card_features_title
    SetupCard.AccessibilityNote -> R.string.onboarding_setup_card_accessibility_title
}

private fun SetupCard.messageRes(): Int = when (this) {
    SetupCard.Customisation -> R.string.onboarding_setup_card_customisation_message
    SetupCard.Features -> R.string.onboarding_setup_card_features_message
    SetupCard.AccessibilityNote -> R.string.onboarding_setup_card_accessibility_message
}

private const val SETUP_CARD_ALPHA = 0.8f

@Preview(widthDp = 360)
@Composable
private fun SetupCardsScreenPreview() {
    DastLauncherTheme { SetupCardsScreen(SetupCardsUiState(), onEvent = {}) }
}

@Preview(widthDp = 360)
@Composable
private fun SetupCardsScreenOneLeftPreview() {
    DastLauncherTheme {
        SetupCardsScreen(
            SetupCardsUiState(cards = listOf(SetupCard.AccessibilityNote)),
            onEvent = {},
        )
    }
}

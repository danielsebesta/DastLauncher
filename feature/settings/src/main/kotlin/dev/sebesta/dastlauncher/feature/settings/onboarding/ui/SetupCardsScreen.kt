package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import dev.sebesta.dastlauncher.core.designsystem.component.InlineBanner
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialSlideInHorizontally
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialSlideOutHorizontally
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperCardSurface
import dev.sebesta.dastlauncher.feature.settings.R

@Composable
internal fun SetupCardsScreen(
    state: SetupCardsUiState,
    onEvent: (SetupCardsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!state.loaded) return
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    AnimatedContent(
        targetState = state.cards.firstOrNull(),
        modifier = modifier,
        transitionSpec = {
            spatialSlideInHorizontally(effects, spatial) { width -> width / CARD_TRAVEL_DIVISOR } togetherWith
                spatialSlideOutHorizontally(effects, spatial) { width -> -width / CARD_TRAVEL_DIVISOR }
        },
        label = "setup card",
    ) { card ->
        if (card != null) SetupCardBanner(card, onEvent)
    }
}

@Composable
private fun SetupCardBanner(card: SetupCard, onEvent: (SetupCardsEvent) -> Unit) {
    WallpaperCardSurface {
        InlineBanner(
            title = stringResource(card.titleRes()),
            message = stringResource(card.messageRes()),
            confirmLabel = stringResource(R.string.onboarding_setup_card_open_settings),
            onConfirm = { onEvent(SetupCardsEvent.OpenRequested(card)) },
            dismissLabel = stringResource(R.string.onboarding_setup_card_dismiss),
            onDismiss = { onEvent(SetupCardsEvent.Dismissed(card)) },
        )
    }
}

private const val CARD_TRAVEL_DIVISOR = 4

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

@Preview(widthDp = 360)
@Composable
private fun SetupCardsScreenPreview() {
    DastLauncherTheme { SetupCardsScreen(SetupCardsUiState(SetupCard.entries, loaded = true), onEvent = {}) }
}

@Preview(widthDp = 360)
@Composable
private fun SetupCardsScreenOneLeftPreview() {
    DastLauncherTheme {
        SetupCardsScreen(
            SetupCardsUiState(cards = listOf(SetupCard.AccessibilityNote), loaded = true),
            onEvent = {},
        )
    }
}

package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastButtonState

@Composable
internal fun DastButtonChooserSheet(state: DastButtonState, onEvent: (HomeEvent) -> Unit) {
    DastQuickPickSheet(
        state = state,
        onPick = { slot, action -> onEvent(HomeEvent.DastButtonPicked(slot, action)) },
        onMoreInSettings = {
            onEvent(HomeEvent.DastButtonChooserDismissed)
            onEvent(HomeEvent.OpenSettingsRequested)
        },
        onDismiss = { onEvent(HomeEvent.DastButtonChooserDismissed) },
    )
}

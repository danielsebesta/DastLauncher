package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastButtonState

/**
 * The Dast Button's quick pick over home (parity L7, X5), opened by a long-press or by the button's TalkBack action:
 * a pick is written at once and closes the sheet, and Settings holds the rest.
 */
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

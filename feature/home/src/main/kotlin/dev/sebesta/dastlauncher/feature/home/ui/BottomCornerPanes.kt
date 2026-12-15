package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.dastbutton.toHomeEvent

/**
 * The bottom corner on the thumb side and the one button in it, the Dast Button (parity L7, X5): above the
 * navigation bar by 16 dp and 20 dp in from the side edge (design brief section 3). Turned off, nothing is composed.
 */
@Composable
internal fun BoxScope.BottomCornerPanes(scene: HomeScene, onEvent: (HomeEvent) -> Unit) {
    val button = scene.state.dastButton ?: return
    val gestures = scene.gestures
    DastButton(
        state = button,
        onAction = { action -> action.toHomeEvent()?.let(onEvent) },
        onChoose = { onEvent(HomeEvent.DastButtonChooserRequested) },
        modifier = Modifier
            .align(
                if (scene.state.preferences.thumbSide ==
                    ThumbSide.Right
                ) {
                    Alignment.BottomEnd
                } else {
                    Alignment.BottomStart
                },
            )
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
            .padding(horizontal = HomeTokens.ActionButtonSideMargin, vertical = HomeTokens.ActionButtonBottomMargin)
            .onGloballyPositioned { gestures.actionButtonBounds = it.boundsInWindow() },
    )
}

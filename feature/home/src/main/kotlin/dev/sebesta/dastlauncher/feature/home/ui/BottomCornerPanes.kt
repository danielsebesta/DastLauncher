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
import dev.sebesta.dastlauncher.core.datastore.ActionButtonAction
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.HomeEvent

/** The bottom corner on the thumb side: the action button and, while enabled, the corner quick actions (parity X5). */
@Composable
internal fun BoxScope.BottomCornerPanes(scene: HomeScene, onEvent: (HomeEvent) -> Unit) {
    ActionButtonPane(scene, onEvent)
    CornerActionButtonPane(scene, onEvent)
}

/**
 * The action button in the bottom corner on the thumb side: above the navigation bar by 16 dp and 20 dp in from the
 * side edge (design brief section 3).
 */
@Composable
private fun BoxScope.ActionButtonPane(scene: HomeScene, onEvent: (HomeEvent) -> Unit) {
    val preferences = scene.state.preferences
    val gestures = scene.gestures
    HomeActionButton(
        tap = preferences.actionButtonTap,
        swipeUp = preferences.actionButtonSwipeUp,
        onAction = { action -> onEvent(action.toEvent()) },
        onChooseActions = { onEvent(HomeEvent.ActionButtonSettingsRequested) },
        modifier = Modifier
            .align(if (preferences.thumbSide == ThumbSide.Right) Alignment.BottomEnd else Alignment.BottomStart)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
            .padding(horizontal = HomeTokens.ActionButtonSideMargin, vertical = HomeTokens.ActionButtonBottomMargin)
            .onGloballyPositioned { gestures.actionButtonBounds = it.boundsInWindow() },
    )
}

private fun ActionButtonAction.toEvent(): HomeEvent = when (this) {
    ActionButtonAction.Search -> HomeEvent.OpenSearchRequested
    ActionButtonAction.Camera -> HomeEvent.CameraRequested
}

/**
 * The optional corner quick-action button (parity X5): same thumb-side corner as the action button, one zone
 * above it so the two never overlap. Off by default; when off nothing is composed and no bounds are reported.
 */
@Composable
private fun BoxScope.CornerActionButtonPane(scene: HomeScene, onEvent: (HomeEvent) -> Unit) {
    if (!scene.state.preferences.cornerActionEnabled) return
    val gestures = scene.gestures
    val thumbSide = scene.state.preferences.thumbSide
    CornerActionsButton(
        onClick = { onEvent(HomeEvent.CornerActionsRequested) },
        modifier = Modifier
            .align(if (thumbSide == ThumbSide.Right) Alignment.BottomEnd else Alignment.BottomStart)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
            .padding(
                horizontal = HomeTokens.ActionButtonSideMargin,
                vertical = HomeTokens.CornerActionBottomMargin,
            )
            .onGloballyPositioned { gestures.cornerActionBounds = it.boundsInWindow() },
    )
}

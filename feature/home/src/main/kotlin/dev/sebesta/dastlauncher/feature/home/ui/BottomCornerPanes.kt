package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.motion.RetainedAnimatedVisibility
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialFadeIn
import dev.sebesta.dastlauncher.core.designsystem.motion.spatialFadeOut
import dev.sebesta.dastlauncher.core.designsystem.motion.thumbCornerOrigin
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastButtonState
import dev.sebesta.dastlauncher.feature.home.dastbutton.toHomeEvent

private const val DAST_BUTTON_HIDDEN_SCALE = 0.8f

private fun HomeScene.cornerButton(): DastButtonState? {
    val hiddenUntilRelease = state.dastButton == null && column.scrubbingList
    return if (column.showsList && !hiddenUntilRelease) DastButtonState.SearchInList else state.dastButton
}

@Composable
internal fun BoxScope.BottomCornerPanes(scene: HomeScene, onEvent: (HomeEvent) -> Unit) {
    val button = scene.cornerButton()
    val gestures = scene.gestures
    val thumbSideIsRight = scene.state.preferences.thumbSide == ThumbSide.Right
    val alignment = if (thumbSideIsRight) Alignment.BottomEnd else Alignment.BottomStart
    ExpressiveMotion {
        val effects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
        val spatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
        RetainedAnimatedVisibility(
            value = button?.takeUnless { scene.state.editingFavourites },
            enter = spatialFadeIn(
                effects,
                spatial,
                initialScale = DAST_BUTTON_HIDDEN_SCALE,
                transformOrigin = thumbCornerOrigin(thumbSideIsRight),
            ),
            exit = spatialFadeOut(
                effects,
                spatial,
                targetScale = DAST_BUTTON_HIDDEN_SCALE,
                transformOrigin = thumbCornerOrigin(thumbSideIsRight),
            ),
            modifier = Modifier
                .align(alignment)
                .graphicsLayer { alpha = 1f - gestures.controller.strength.value.coerceIn(0f, 1f) },
            label = "dast button",
        ) { activeButton ->
            DisposableEffect(gestures) { onDispose { gestures.actionButtonBounds = Rect.Zero } }
            DastButton(
                state = activeButton,
                onAction = { action -> action.toHomeEvent()?.let(onEvent) },
                onChoose = { onEvent(HomeEvent.DastButtonChooserRequested) },
                modifier = Modifier
                    .windowInsetsPadding(
                        homeInsets().only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
                    )
                    .padding(
                        horizontal = HomeTokens.ActionButtonSideMargin,
                        vertical = HomeTokens.ActionButtonBottomMargin,
                    )
                    .onGloballyPositioned { gestures.actionButtonBounds = it.boundsInWindow() },
            )
        }
    }
}

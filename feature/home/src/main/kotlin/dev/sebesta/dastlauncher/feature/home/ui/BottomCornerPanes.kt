package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.motion.RetainedAnimatedVisibility
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.dastbutton.toHomeEvent

private const val DAST_BUTTON_HIDDEN_SCALE = 0.8f

/**
 * The bottom corner on the thumb side and the one button in it, the Dast Button (parity L7, X5): above the
 * navigation bar by 16 dp and 20 dp in from the side edge (design brief section 3). Turned off, nothing is composed,
 * and turning it on or off animates enter and exit while retaining the last valid button state.
 */
@Composable
internal fun BoxScope.BottomCornerPanes(scene: HomeScene, onEvent: (HomeEvent) -> Unit) {
    val button = scene.state.dastButton
    val gestures = scene.gestures
    val alignment = if (scene.state.preferences.thumbSide == ThumbSide.Right) {
        Alignment.BottomEnd
    } else {
        Alignment.BottomStart
    }
    ExpressiveMotion {
        val effects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
        val spatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
        RetainedAnimatedVisibility(
            value = button,
            enter = fadeIn(effects) + scaleIn(spatial, initialScale = DAST_BUTTON_HIDDEN_SCALE),
            exit = fadeOut(effects) + scaleOut(spatial, targetScale = DAST_BUTTON_HIDDEN_SCALE),
            modifier = Modifier.align(alignment),
            label = "dast button",
        ) { activeButton ->
            DastButton(
                state = activeButton,
                onAction = { action -> action.toHomeEvent()?.let(onEvent) },
                onChoose = { onEvent(HomeEvent.DastButtonChooserRequested) },
                modifier = Modifier
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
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

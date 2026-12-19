package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.designsystem.component.DastMark
import dev.sebesta.dastlauncher.core.designsystem.focus.focusRing
import dev.sebesta.dastlauncher.core.designsystem.focus.rememberFocusRingColors
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.shape.chosenIconShapeOrNull
import dev.sebesta.dastlauncher.core.designsystem.shape.roundedCornerShape
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.ui.input.onContextMenuKey
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.dastbutton.DastButtonState

@Composable
internal fun DastButton(
    state: DastButtonState,
    onAction: (DastButtonAction) -> Unit,
    onChoose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactions = remember { MutableInteractionSource() }
    val pressed = interactions.collectIsPressedAsState()
    val currentOnAction by rememberUpdatedState(onAction)
    val currentOnChoose by rememberUpdatedState(onChoose)
    val currentSwipeUp by rememberUpdatedState(state.swipeUp)
    val name = state.tap.label(state.tapApp)
    val tapState = state.tap.flashlightState(state.torchOn)
    val swipeLabel = stringResource(R.string.home_dast_swipe_up, state.swipeUp.label(state.swipeApp))
    val chooseLabel = stringResource(R.string.home_action_button_choose)
    val swipes = state.swipeUp != DastButtonAction.Nothing
    val swipeProgress = remember { mutableFloatStateOf(0f) }
    ExpressiveMotion {
        val look = rememberDastButtonLook { pressed.value }
        val lift = easedLift { swipeProgress.floatValue }
        Box(
            modifier = modifier
                .size(HomeTokens.ActionButtonSize)
                .dastButtonFocus(onChoose)
                .graphicsLayer {
                    scaleX = look.pressScale.value
                    scaleY = look.pressScale.value
                    clip = true
                    shape = look.shape()
                }
                .background(dastButtonContainer())
                .combinedClickable(
                    interactionSource = interactions,
                    indication = ripple(),
                    role = Role.Button,
                    onClickLabel = name,
                    onLongClickLabel = chooseLabel,
                    onLongClick = onChoose,
                    onClick = { onAction(state.tap) },
                )
                .swipeUpToRun(
                    enabled = swipes,
                    onProgress = { swipeProgress.floatValue = it },
                    onSwipe = { currentOnAction(currentSwipeUp) },
                )
                .dastButtonSemantics(
                    name,
                    tapState,
                    swipeLabel,
                    chooseLabel,
                    swipes,
                    currentOnAction,
                    currentSwipeUp,
                    currentOnChoose,
                )
                .testTag(HomeTestTags.ACTION_BUTTON),
            contentAlignment = Alignment.Center,
        ) {
            DastButtonGlyph(
                state,
                Modifier.graphicsLayer { translationY = -lift.value * SwipeLiftDistance.toPx() },
            )
        }
    }
}

private class DastButtonLook(
    val pressScale: State<Float>,
    private val corner: State<Dp>,
    private val iconShape: Shape?,
) {
    fun shape(): Shape = iconShape ?: roundedCornerShape(corner.value)
}

@Composable
private fun rememberDastButtonLook(isPressed: () -> Boolean): DastButtonLook {
    val iconShape = chosenIconShapeOrNull()
    val pressed = isPressed()
    val pressScale = animateFloatAsState(
        targetValue = if (pressed && iconShape != null) PRESSED_SCALE else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "dast button press",
    )
    val corner = animateDpAsState(
        targetValue = if (pressed) HomeTokens.ActionButtonPressedCorner else HomeTokens.ActionButtonCorner,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "dast button corner",
    )
    return remember(pressScale, corner, iconShape) { DastButtonLook(pressScale, corner, iconShape) }
}

@Composable
private fun Modifier.dastButtonFocus(onChoose: () -> Unit): Modifier =
    focusRing(rememberFocusRingColors(onWallpaper = true), HomeTokens.ActionButtonCorner)
        .onContextMenuKey(onChoose)

@Composable
private fun dastButtonContainer(): Color =
    DastTheme.onWallpaperColors.accents.container.takeOrElse { MaterialTheme.colorScheme.primaryContainer }

@Composable
private fun dastButtonContent(): Color = DastTheme.onWallpaperColors.accents.onContainer.takeOrElse {
    MaterialTheme.colorScheme.onPrimaryContainer
}

@Composable
private fun DastButtonGlyph(state: DastButtonState, modifier: Modifier = Modifier) {
    val app = state.tapApp
    if (state.showLogo) {
        DastMark(modifier = modifier, tint = dastButtonContent())
    } else if (app != null) {
        AppIcon(id = app.id, label = app.label, modifier = modifier, size = Sizes.RowIcon)
    } else {
        Icon(
            imageVector = state.tap.icon(state.torchOn),
            contentDescription = null,
            tint = dastButtonContent(),
            modifier = modifier.size(Sizes.RowIcon),
        )
    }
}

@Composable
private fun Modifier.swipeUpToRun(enabled: Boolean, onProgress: (Float) -> Unit, onSwipe: () -> Unit): Modifier {
    val haptics = rememberDastHaptics()
    return if (enabled) {
        dastSwipeUp(
            threshold = HomeTokens.ActionButtonSize * HomeTokens.ACTION_SWIPE_SHARE,
            onProgress = onProgress,
            onThreshold = { haptics.perform(DastHaptic.GestureThreshold) },
            onSwipe = onSwipe,
        )
    } else {
        this
    }
}

@Composable
private fun easedLift(progress: () -> Float): State<Float> {
    val current = progress()
    return animateFloatAsState(
        targetValue = current,
        animationSpec = if (current == 0f) MaterialTheme.motionScheme.fastSpatialSpec() else snap(),
        label = "dast button lift",
    )
}

@Preview
@Composable
private fun DastButtonPreview() {
    DastLauncherTheme {
        DastButton(state = DastButtonState(), onAction = {}, onChoose = {})
    }
}

@Preview
@Composable
private fun DastButtonLogoPreview() {
    DastLauncherTheme {
        DastButton(state = DastButtonState(showLogo = true), onAction = {}, onChoose = {})
    }
}

@Preview
@Composable
private fun DastButtonFlashlightOnPreview() {
    DastLauncherTheme {
        DastButton(
            state = DastButtonState(tap = DastButtonAction.Flashlight, torchOn = true),
            onAction = {},
            onChoose = {},
        )
    }
}

private const val PRESSED_SCALE = 0.9f

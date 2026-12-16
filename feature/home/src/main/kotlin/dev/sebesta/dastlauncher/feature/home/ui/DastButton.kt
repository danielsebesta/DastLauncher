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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.DastMark
import dev.sebesta.dastlauncher.core.designsystem.focus.focusRing
import dev.sebesta.dastlauncher.core.designsystem.focus.rememberFocusRingColors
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

/**
 * The Dast Button in the bottom corner on the thumb side (design brief section 3, parity L7 and X5): a tap runs the
 * tap action, a swipe up from the button runs the swipe-up action, and a long-press opens the quick pick of both.
 * Its icon and accessible name follow the tap action, and the flashlight adds its on or off state. It springs to
 * tighter corners while pressed, the expressive moment the brief gives it, and its glyph follows the finger on a
 * swipe up with a tick at the threshold; the motion scheme already honours reduced motion. TalkBack offers the
 * swipe-up action and the quick pick as custom actions, so no gesture is needed.
 */
@Composable
internal fun DastButton(
    state: DastButtonState,
    onAction: (DastButtonAction) -> Unit,
    onChoose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val currentOnAction by rememberUpdatedState(onAction)
    val currentOnChoose by rememberUpdatedState(onChoose)
    val currentSwipeUp by rememberUpdatedState(state.swipeUp)
    val name = state.tap.label(state.tapApp)
    val tapState = state.tap.flashlightState(state.torchOn)
    val swipeLabel = stringResource(R.string.home_dast_swipe_up, state.swipeUp.label(state.swipeApp))
    val chooseLabel = stringResource(R.string.home_action_button_choose)
    val swipes = state.swipeUp != DastButtonAction.Nothing
    var swipeProgress by remember { mutableFloatStateOf(0f) }
    ExpressiveMotion {
        val look = rememberDastButtonLook(pressed)
        val lift = easedLift(swipeProgress)
        Box(
            modifier = modifier
                .size(HomeTokens.ActionButtonSize)
                .dastButtonFocus(onChoose)
                .graphicsLayer {
                    scaleX = look.pressScale
                    scaleY = look.pressScale
                }
                .clip(look.shape)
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
                    onProgress = { swipeProgress = it },
                    onSwipe = { currentOnAction(currentSwipeUp) },
                )
                .semantics {
                    contentDescription = name
                    tapState?.let { stateDescription = it }
                    customActions = listOfNotNull(
                        CustomAccessibilityAction(swipeLabel) {
                            currentOnAction(currentSwipeUp)
                            true
                        }.takeIf { swipes },
                        CustomAccessibilityAction(chooseLabel) {
                            currentOnChoose()
                            true
                        },
                    )
                }
                .testTag(HomeTestTags.ACTION_BUTTON),
            contentAlignment = Alignment.Center,
        ) {
            DastButtonGlyph(state, Modifier.graphicsLayer { translationY = -lift * SwipeLiftDistance.toPx() })
        }
    }
}

/** The button's outline and how far it is squeezed by a press. */
private class DastButtonLook(val shape: Shape, val pressScale: Float)

/**
 * Under a chosen icon shape the outline stays that shape and the press squeezes the whole button; under the system
 * shape the corners tighten as before.
 */
@Composable
private fun rememberDastButtonLook(pressed: Boolean): DastButtonLook {
    val iconShape = chosenIconShapeOrNull()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && iconShape != null) PRESSED_SCALE else 1f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "dast button press",
    )
    val corner by animateDpAsState(
        targetValue = if (pressed) HomeTokens.ActionButtonPressedCorner else HomeTokens.ActionButtonCorner,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "dast button corner",
    )
    return DastButtonLook(iconShape ?: roundedCornerShape(corner), pressScale)
}

/** Keyboard and gamepad on the button: the focus ring, and the context key that opens the chooser (spec rules 1, 6). */
@Composable
private fun Modifier.dastButtonFocus(onChoose: () -> Unit): Modifier =
    focusRing(rememberFocusRingColors(onWallpaper = true), HomeTokens.ActionButtonCorner)
        .onContextMenuKey(onChoose)

/**
 * The button sits on the wallpaper, so it takes the container of the scheme that matches the wallpaper: a deep tone
 * over a dark wallpaper, where the theme's pale one outweighed the rail (polish audit, 2026-12-15).
 */
@Composable
private fun dastButtonContainer(): Color =
    DastTheme.onWallpaperColors.accents.container.takeOrElse { MaterialTheme.colorScheme.primaryContainer }

@Composable
private fun dastButtonContent(): Color = DastTheme.onWallpaperColors.accents.onContainer.takeOrElse {
    MaterialTheme.colorScheme.onPrimaryContainer
}

/** What the button draws: the Dast mark when chosen, else the app's own icon for an app action, else the glyph. */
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

/** The swipe up from the button: the finger drags the glyph, and the threshold gives a tick. */
@Composable
private fun Modifier.swipeUpToRun(enabled: Boolean, onProgress: (Float) -> Unit, onSwipe: () -> Unit): Modifier {
    val haptics = LocalHapticFeedback.current
    return if (enabled) {
        dastSwipeUp(
            threshold = HomeTokens.ActionButtonSize * HomeTokens.ACTION_SWIPE_SHARE,
            onProgress = onProgress,
            onThreshold = { haptics.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate) },
            onSwipe = onSwipe,
        )
    } else {
        this
    }
}

/** The glyph follows the finger exactly while it drags, then springs back with the motion scheme. */
@Composable
private fun easedLift(progress: Float): Float = animateFloatAsState(
    targetValue = progress,
    animationSpec = if (progress == 0f) MaterialTheme.motionScheme.fastSpatialSpec() else snap(),
    label = "dast button lift",
).value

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

// Deep enough to feel under the thumb, shallow enough that the shape still reads while pressed.
private const val PRESSED_SCALE = 0.9f

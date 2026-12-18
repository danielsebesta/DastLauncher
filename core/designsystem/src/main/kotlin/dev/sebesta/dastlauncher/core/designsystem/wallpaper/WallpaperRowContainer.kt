package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalInputModeManager
import dev.sebesta.dastlauncher.core.designsystem.focus.drawFocusRing
import dev.sebesta.dastlauncher.core.designsystem.focus.rememberFocusRingColors
import dev.sebesta.dastlauncher.core.designsystem.shape.roundedCornerShape
import dev.sebesta.dastlauncher.core.designsystem.theme.CornerRadius
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

/**
 * The rounded plate a row drawn straight on the wallpaper wears only while it is in use: pressed, hovered or
 * focused, or [active] for a use the row's own click does not see, such as a drag, a swipe or a rail choose. At
 * rest it draws nothing at all, so home reads as text on the wallpaper lifted by [OnWallpaperColors.shadow] rather
 * than a column of dark cards (maintainer, 2026-12-15).
 *
 * Keyboard, D-pad and gamepad focus also draws the focus ring of
 * [dev.sebesta.dastlauncher.core.designsystem.focus.FocusRing] around the plate: the plate alone is a 24 % tint, far
 * from the 3:1 a focus indicator needs on a busy wallpaper.
 *
 * The plate spans the whole row, icon and label together, and grows in from slightly smaller while it fades in, over
 * the theme's default effects spec. The theme swaps that spec for a snap while reduced motion is on, so the plate
 * then appears at once at full size and nothing moves.
 *
 * The progress is read only while drawing, so the fade does not recompose the row on every frame.
 *
 * [interactionSource] must be the one the row's click modifier collects into, so the two never disagree about
 * whether the row is down.
 *
 * A parent that claims the touch mid-gesture (home's arbiter taking a long-press or a row swipe) consumes the
 * move and the up in the initial pass, so the row's click never sees them and its press interaction would stay
 * down for good, leaving the plate lit in the list after the menu closed (maintainer, 2026-12-17). The row
 * therefore watches the initial pass itself: a change that arrives already consumed cancels the outstanding
 * press, and the plate fades out on the theme's effects spec like any other release.
 */
@Composable
fun Modifier.wallpaperRowContainer(
    interactionSource: MutableInteractionSource,
    active: Boolean = false,
    shape: Shape = roundedCornerShape(CornerRadius.RowPlate),
): Modifier {
    val outstandingPress = remember { OutstandingPress() }
    TrackOutstandingPress(interactionSource, outstandingPress)
    val pressed by interactionSource.collectIsPressedAsState()
    val hovered by interactionSource.collectIsHoveredAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val inputMode = LocalInputModeManager.current
    val ring = rememberFocusRingColors(onWallpaper = true)
    val touched = pressed || hovered || focused
    val progress = animateFloatAsState(
        targetValue = if (active || touched) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "wallpaperRowContainer",
    )
    // Over the solid list scrim the rows read the surface roles, which carry no on-wallpaper tone: the plate is then
    // the tonal highlight the scrubbed row already uses, so a list row still answers a press.
    val onWallpaper = DastTheme.onWallpaperColors.container
    val container = if (onWallpaper.alpha > 0f) onWallpaper else MaterialTheme.colorScheme.secondaryContainer
    return cancelPressWhenClaimed(interactionSource, outstandingPress).drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        onDrawBehind {
            if (focused && inputMode.inputMode == InputMode.Keyboard) drawFocusRing(ring, CornerRadius.RowPlate)
            val shown = progress.value
            if (shown > 0f) {
                val grow = PLATE_START_SCALE + (1f - PLATE_START_SCALE) * shown
                scale(grow) { drawOutline(outline, container, alpha = shown) }
            }
        }
    }
}

/** The plate starts this much smaller than the row and grows to it as it fades in. */
private const val PLATE_START_SCALE = 0.94f

/** The press the row's click has emitted and not yet released or cancelled, shared with the pointer watcher. */
private class OutstandingPress {
    var press: PressInteraction.Press? = null

    fun settle(ended: Interaction) {
        val started = when (ended) {
            is PressInteraction.Release -> ended.press
            is PressInteraction.Cancel -> ended.press
            else -> null
        }
        if (started != null && press == started) press = null
    }
}

@Composable
private fun TrackOutstandingPress(interactionSource: MutableInteractionSource, outstanding: OutstandingPress) {
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Press) {
                outstanding.press = interaction
            } else {
                outstanding.settle(
                    interaction,
                )
            }
        }
    }
}

private fun Modifier.cancelPressWhenClaimed(
    interactionSource: MutableInteractionSource,
    outstanding: OutstandingPress,
): Modifier = pointerInput(interactionSource) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val press = outstanding.press
            if (press != null && event.changes.any { it.isConsumed }) {
                outstanding.press = null
                interactionSource.tryEmit(PressInteraction.Cancel(press))
            }
        }
    }
}

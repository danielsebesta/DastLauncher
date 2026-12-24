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

@Composable
fun Modifier.wallpaperRowContainer(
    interactionSource: MutableInteractionSource,
    active: Boolean = false,
    shape: Shape = roundedCornerShape(CornerRadius.RowPlate),
    touch: RowTouch = rememberRowTouch(),
): Modifier {
    val outstandingPress = remember { OutstandingPress() }
    TrackOutstandingPress(interactionSource, outstandingPress)
    val pressed by interactionSource.collectIsPressedAsState()
    val hovered by interactionSource.collectIsHoveredAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val inputMode = LocalInputModeManager.current
    val ring = rememberFocusRingColors(onWallpaper = true)
    val touched = touch.isShown || pressed || hovered || focused
    val lit = active || touched
    val motion = MaterialTheme.motionScheme
    val progress = animateFloatAsState(
        targetValue = if (lit) 1f else 0f,
        animationSpec = if (lit) motion.fastEffectsSpec() else motion.defaultEffectsSpec(),
        label = "wallpaperRowContainer",
    )
    val onWallpaper = DastTheme.onWallpaperColors.container
    val container = if (onWallpaper.alpha > 0f) onWallpaper else MaterialTheme.colorScheme.secondaryContainer
    return cancelPressWhenClaimed(interactionSource, outstandingPress).followedBy(touch).drawWithCache {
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

private const val PLATE_START_SCALE = 0.94f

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

private fun Modifier.followedBy(touch: RowTouch): Modifier = pointerInput(touch) {
    awaitPointerEventScope {
        while (true) with(touch) { follow() }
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

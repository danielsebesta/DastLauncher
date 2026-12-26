package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.overscroll
import androidx.compose.foundation.withoutEventHandling
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics
import dev.sebesta.dastlauncher.core.designsystem.motion.HomeMotionDefaults
import dev.sebesta.dastlauncher.core.ui.input.onWheelScroll

@Composable
internal fun Modifier.openListOnWheel(enabled: Boolean, open: () -> Unit): Modifier = onWheelScroll { delta ->
    val opens = delta > 0f && enabled
    if (opens) open()
    opens
}

internal fun Modifier.pulledBy(pull: OverscrollEffect?): Modifier =
    if (pull == null) this else overscroll(pull.withoutEventHandling())

internal fun Modifier.azExitLayer(transition: HomeAzTransition, shiftPx: Float): Modifier = graphicsLayer {
    val exit = transition.exit.floatValue.coerceIn(0f, 1f)
    alpha = 1f - exit
    translationY = shiftPx * exit
}

internal fun Modifier.homeDropLayer(transition: HomeAzTransition, offsetPx: Float): Modifier = graphicsLayer {
    val drop = transition.homeDrop.floatValue.coerceIn(0f, 1f)
    val scale = HomeMotionDefaults.HOME_DROP_SCALE_FROM +
        (1f - HomeMotionDefaults.HOME_DROP_SCALE_FROM) * drop
    translationY = -offsetPx * (1f - drop)
    scaleX = scale
    scaleY = scale
    alpha = transition.homeDropAlpha.floatValue.coerceIn(0f, 1f)
}

internal fun Modifier.blockTouches(enabled: Boolean): Modifier = if (!enabled) {
    this
} else {
    pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
            }
        }
    }
}

internal fun Modifier.silencedWhen(silenced: Boolean): Modifier =
    if (silenced) clearAndSetSemantics {} else this

internal fun Modifier.headerLayer(
    scene: HomeScene,
    dropOffsetPx: Float,
    overscrollMaxTravelPx: Float,
    headerExtraMaxPx: Float,
): Modifier = graphicsLayer {
    val transition = scene.column.azTransition
    val dropActive = transition.active
    val drop = transition.homeDrop.floatValue.coerceIn(0f, 1f)
    val extra = scene.gestures.motion?.let {
        overscrollHeaderExtraPx(it.overscrollPx.floatValue, overscrollMaxTravelPx, headerExtraMaxPx)
    } ?: 0f
    compositingStrategy = CompositingStrategy.ModulateAlpha
    val resting = if (dropActive) -dropOffsetPx * (1f - drop) else -scene.headerShift()
    translationY = resting + extra
    alpha = if (dropActive) {
        (1f - scene.scrim.visible) * transition.homeDropAlpha.floatValue.coerceIn(0f, 1f)
    } else {
        scene.headerAlpha()
    }
    val scale = if (dropActive) {
        HomeMotionDefaults.HOME_DROP_SCALE_FROM + (1f - HomeMotionDefaults.HOME_DROP_SCALE_FROM) * drop
    } else {
        1f
    }
    scaleX = scale
    scaleY = scale
}

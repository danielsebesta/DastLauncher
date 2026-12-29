package dev.sebesta.dastlauncher.feature.settings.ui.gesturedemo

import android.view.ViewConfiguration
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.core.gestures.GestureTouchContext
import dev.sebesta.dastlauncher.core.gestures.HomeGestureRecognizer
import dev.sebesta.dastlauncher.core.gestures.PlatformTimings
import dev.sebesta.dastlauncher.core.gestures.TouchOrigin
import dev.sebesta.dastlauncher.core.model.ThumbSide

@Composable
internal fun Modifier.sandboxTouchInput(
    origin: TouchOrigin,
    thumbSide: ThumbSide,
    onTravel: (Float) -> Unit,
    onGesture: (ConfigurableGesture) -> Unit,
): Modifier {
    val currentOnTravel by rememberUpdatedState(onTravel)
    val currentOnGesture by rememberUpdatedState(onGesture)
    val timings = rememberPlatformTimings()
    val density = LocalDensity.current
    val touch = remember(origin, thumbSide, timings, density) {
        SandboxTouch(
            density = density,
            slopPx = timings.touchSlopDp * density.density,
            recognizer = HomeGestureRecognizer(timings),
            context = GestureTouchContext(origin = origin, thumbSide = thumbSide),
            onTravel = { currentOnTravel(it) },
            onGesture = { currentOnGesture(it) },
        )
    }
    return pointerInput(touch) {
        awaitEachGesture { follow(touch, timings.longPressTimeoutMs) }
    }
}

@Composable
private fun rememberPlatformTimings(): PlatformTimings {
    val context = LocalContext.current
    val density = LocalDensity.current
    val platform = LocalViewConfiguration.current
    return remember(context, density, platform) {
        PlatformTimings(
            touchSlopDp = platform.touchSlop / density.density,
            longPressTimeoutMs = platform.longPressTimeoutMillis,
            doubleTapTimeoutMs = platform.doubleTapTimeoutMillis,
            doubleTapSlopDp = ViewConfiguration.get(context).scaledDoubleTapSlop / density.density,
        )
    }
}

private suspend fun AwaitPointerEventScope.follow(touch: SandboxTouch, longPressMillis: Long) {
    val down = awaitFirstDown()
    touch.down(down)
    val heldAt = down.uptimeMillis + longPressMillis
    var last = down
    var holdPending = touch.canHold
    while (last.pressed) {
        val event = if (holdPending) {
            withTimeoutOrNull((heldAt - last.uptimeMillis).coerceAtLeast(1)) { awaitPointerEvent() }
        } else {
            awaitPointerEvent()
        }
        if (event == null) {
            holdPending = false
            touch.held(heldAt)
        } else {
            val change = event.changes.firstOrNull { it.id == down.id }
            if (change == null || change.isConsumed) return touch.cancelled()
            if (change.pressed) touch.moved(change) else touch.lifted(change)
            last = change
        }
    }
}

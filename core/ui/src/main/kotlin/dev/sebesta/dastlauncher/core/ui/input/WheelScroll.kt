package dev.sebesta.dastlauncher.core.ui.input

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput

/**
 * Reports a scroll wheel or two-finger trackpad scroll over this control (accessibility-input spec, rule 9): [onScroll]
 * gets the vertical delta, positive for down, and returns true to take the event. Without it a wheel does nothing over
 * a surface that has no scrolling content of its own, such as home at rest, where the app list is not yet open.
 */
@Composable
fun Modifier.onWheelScroll(onScroll: (Float) -> Boolean): Modifier {
    val currentOnScroll by rememberUpdatedState(onScroll)
    return pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                if (event.type != PointerEventType.Scroll) continue
                val delta = event.changes.sumOf { it.scrollDelta.y.toDouble() }.toFloat()
                if (delta != 0f && currentOnScroll(delta)) event.changes.forEach { it.consume() }
            }
        }
    }
}

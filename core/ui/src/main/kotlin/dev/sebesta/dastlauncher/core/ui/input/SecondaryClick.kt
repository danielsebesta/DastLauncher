package dev.sebesta.dastlauncher.core.ui.input

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput

/**
 * The mouse and trackpad equivalent of a long press on this control (accessibility-input spec, rule 8): a press of the
 * secondary button, the right click, runs [onClick] and is consumed, so the control's own click never sees it.
 * Touch and the primary button are left alone.
 */
@Composable
fun Modifier.onSecondaryClick(onClick: () -> Unit): Modifier {
    val currentOnClick by rememberUpdatedState(onClick)
    return pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull() ?: continue
                val secondary = event.buttons.isSecondaryPressed && change.type == PointerType.Mouse
                if (event.type == PointerEventType.Press && secondary) {
                    currentOnClick()
                    event.changes.forEach { it.consume() }
                }
            }
        }
    }
}

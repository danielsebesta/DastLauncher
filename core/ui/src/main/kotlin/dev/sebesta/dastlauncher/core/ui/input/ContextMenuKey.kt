package dev.sebesta.dastlauncher.core.ui.input

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type

/**
 * The keyboard and gamepad equivalent of a long press on this control (accessibility-input spec, rule 6): Shift+Enter,
 * Shift+F10, the Menu key and gamepad X run [onKey] while the control or something inside it has focus. Both phases
 * of the key are taken, so the control's own click does not also fire when the Enter is released.
 */
fun Modifier.onContextMenuKey(onKey: () -> Unit): Modifier = onPreviewKeyEvent { event ->
    if (LauncherKeyMap.actionFor(event) != LauncherKeyAction.ContextMenu) return@onPreviewKeyEvent false
    if (event.type == KeyEventType.KeyDown && event.isFirstPress()) onKey()
    true
}

private fun androidx.compose.ui.input.key.KeyEvent.isFirstPress(): Boolean =
    nativeKeyEvent.repeatCount == 0

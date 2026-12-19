package dev.sebesta.dastlauncher.core.ui.input

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type

fun Modifier.onContextMenuKey(onKey: () -> Unit): Modifier = onPreviewKeyEvent { event ->
    if (LauncherKeyMap.actionFor(event) != LauncherKeyAction.ContextMenu) return@onPreviewKeyEvent false
    if (event.type == KeyEventType.KeyDown && event.isFirstPress()) onKey()
    true
}

private fun androidx.compose.ui.input.key.KeyEvent.isFirstPress(): Boolean =
    nativeKeyEvent.repeatCount == 0

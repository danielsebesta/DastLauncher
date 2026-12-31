package dev.sebesta.dastlauncher.core.ui.input

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type

fun Modifier.sendsSectionKeys(host: LauncherKeyHost?): Modifier = onKeyEvent { event -> host.takesSectionKey(event) }

fun Modifier.sendsSectionKeysBeforeScrolling(host: LauncherKeyHost?): Modifier =
    onPreviewKeyEvent { event -> host.takesSectionKey(event) }

private fun LauncherKeyHost?.takesSectionKey(event: KeyEvent): Boolean {
    val action = LauncherKeyMap.actionFor(event)?.takeIf { it in SECTION_ACTIONS }
    return this != null && action != null && event.type == KeyEventType.KeyDown && dispatch(action)
}

private val SECTION_ACTIONS = setOf(
    LauncherKeyAction.PreviousSection,
    LauncherKeyAction.NextSection,
    LauncherKeyAction.FirstSection,
    LauncherKeyAction.LastSection,
)

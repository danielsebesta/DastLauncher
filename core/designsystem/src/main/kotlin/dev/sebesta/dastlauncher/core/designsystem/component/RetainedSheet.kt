package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Composable
fun <T : Any> RetainedSheet(value: T?, content: @Composable (T) -> Unit) {
    var retained by remember { mutableStateOf(value) }
    if (value != null) retained = value
    val owner = LocalSheetExit.current
    val exit = remember(owner) { SheetExit(owner) }
    val released = value == null
    SideEffect { exit.released = released }
    LaunchedEffect(released, exit.openSheets) { if (released && exit.openSheets == 0) retained = null }
    val shown = retained ?: return
    CompositionLocalProvider(LocalSheetExit provides exit) { content(shown) }
}

@Composable
fun RetainedSheet(visible: Boolean, content: @Composable () -> Unit) =
    RetainedSheet(Unit.takeIf { visible }) { content() }

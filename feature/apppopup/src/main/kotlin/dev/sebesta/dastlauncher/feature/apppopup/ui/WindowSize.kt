package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.DpSize

/** The current window, in dp, from the window container rather than the configuration screen size. */
@Composable
internal fun windowSize(): DpSize {
    val container = LocalWindowInfo.current.containerSize
    return with(LocalDensity.current) { DpSize(container.width.toDp(), container.height.toDp()) }
}

package dev.sebesta.dastlauncher.core.designsystem.illustration

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
@ReadOnlyComposable
fun hasRoomForIllustration(): Boolean {
    val density = LocalDensity.current
    val height = with(density) { LocalWindowInfo.current.containerSize.height.toDp() }
    return leavesRoomForText(height, density.fontScale)
}

internal fun leavesRoomForText(windowHeight: Dp, fontScale: Float): Boolean =
    windowHeight >= RoomyWindowHeight && fontScale < LARGE_FONT_SCALE

private val RoomyWindowHeight = 480.dp
private const val LARGE_FONT_SCALE = 1.5f

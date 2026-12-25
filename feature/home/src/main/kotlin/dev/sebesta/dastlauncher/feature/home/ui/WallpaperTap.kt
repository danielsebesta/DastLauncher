package dev.sebesta.dastlauncher.feature.home.ui

import android.app.WallpaperManager
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalView
import kotlin.math.roundToInt

@Composable
internal fun rememberWallpaperTap(): (Offset) -> Unit {
    val view = LocalView.current
    val wallpaper = remember(view) { WallpaperManager.getInstance(view.context) }
    return remember(view, wallpaper) { { position -> wallpaper.tellAboutTap(view, position) } }
}

private fun WallpaperManager.tellAboutTap(view: View, position: Offset) {
    val window = view.windowToken ?: return
    val origin = IntArray(2).also(view::getLocationOnScreen)
    sendWallpaperCommand(
        window,
        WallpaperManager.COMMAND_TAP,
        origin[0] + position.x.roundToInt(),
        origin[1] + position.y.roundToInt(),
        0,
        null,
    )
}

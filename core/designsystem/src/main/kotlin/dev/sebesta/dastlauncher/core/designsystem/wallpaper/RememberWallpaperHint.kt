package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import android.app.WallpaperColors
import android.app.WallpaperManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext

// Below API 31 the system's dark-text hint is not public, so it is estimated from the primary colour.
private const val DARK_TEXT_LUMINANCE_THRESHOLD = 0.5f

/** Reads the home-screen wallpaper's colours and follows changes to them. */
@Composable
fun rememberWallpaperHint(): WallpaperHint {
    val context = LocalContext.current
    val wallpaperManager = remember(context) { WallpaperManager.getInstance(context) }
    var hint by remember(wallpaperManager) {
        mutableStateOf(wallpaperManager.getWallpaperColors(WallpaperManager.FLAG_SYSTEM).toHint())
    }
    DisposableEffect(wallpaperManager) {
        val listener = WallpaperManager.OnColorsChangedListener { colors, which ->
            if (which and WallpaperManager.FLAG_SYSTEM != 0) hint = colors.toHint()
        }
        wallpaperManager.addOnColorsChangedListener(listener, Handler(Looper.getMainLooper()))
        onDispose { wallpaperManager.removeOnColorsChangedListener(listener) }
    }
    return hint
}

private fun WallpaperColors?.toHint(): WallpaperHint {
    if (this == null) return WallpaperHint.NoColors
    val colors = listOfNotNull(primaryColor, secondaryColor, tertiaryColor).map { Color(it.toArgb()) }
    val supportsDarkText = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        colorHints and WallpaperColors.HINT_SUPPORTS_DARK_TEXT != 0
    } else {
        colors.first().luminance() > DARK_TEXT_LUMINANCE_THRESHOLD
    }
    return WallpaperHint(colors = colors, supportsDarkText = supportsDarkText)
}

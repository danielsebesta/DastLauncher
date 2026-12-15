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
        mutableStateOf(wallpaperHintOrNone { wallpaperManager.getWallpaperColors(WallpaperManager.FLAG_SYSTEM) })
    }
    DisposableEffect(wallpaperManager) {
        val listener = WallpaperManager.OnColorsChangedListener { colors, which ->
            if (which and WallpaperManager.FLAG_SYSTEM != 0) {
                // A malformed report keeps the colours already read rather than failing the composition.
                hint = runCatching { colors.toHint() }.getOrElse { hint }
            }
        }
        // A wallpaper service that is dead or refuses the caller throws here too, and nothing below the theme catches
        // it: a failed registration only means the colours stay as they were read.
        val registered = try {
            wallpaperManager.addOnColorsChangedListener(listener, Handler(Looper.getMainLooper()))
            true
        } catch (_: Exception) {
            false
        }
        onDispose {
            if (registered) {
                try {
                    wallpaperManager.removeOnColorsChangedListener(listener)
                } catch (_: Exception) {
                    // The service is going away; there is nothing left to unregister from.
                }
            }
        }
    }
    return hint
}

/**
 * The system's colours for the home-screen wallpaper, or [WallpaperHint.NoColors] when it fails to answer.
 *
 * `getWallpaperColors` throws `SecurityException` on OEM builds that guard the wallpaper service and fails on a
 * wallpaper service that has died; the theme reads this on every screen, so a failure must not crash it.
 */
internal fun wallpaperHintOrNone(read: () -> WallpaperColors?): WallpaperHint =
    runCatching(read).getOrNull().toHint()

/**
 * Whether dark text is estimated to read well on a wallpaper reporting [colors], below API 31 where the system's own
 * hint is not public. A wallpaper that reports no colours gets the light text, as [WallpaperHint.NoColors] does.
 */
internal fun estimatesDarkText(colors: List<Color>): Boolean =
    (colors.firstOrNull()?.luminance() ?: 0f) > DARK_TEXT_LUMINANCE_THRESHOLD

private fun WallpaperColors?.toHint(): WallpaperHint {
    if (this == null) return WallpaperHint.NoColors
    val colors = listOfNotNull(primaryColor, secondaryColor, tertiaryColor).map { Color(it.toArgb()) }
    val supportsDarkText = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        colorHints and WallpaperColors.HINT_SUPPORTS_DARK_TEXT != 0
    } else {
        estimatesDarkText(colors)
    }
    return WallpaperHint(colors = colors, supportsDarkText = supportsDarkText)
}

package dev.sebesta.dastlauncher.feature.home.ui

import android.app.Activity
import androidx.activity.compose.LocalActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.luminance
import androidx.core.view.WindowCompat
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

/**
 * Status-bar (and navigation-bar) icon appearance for Home: the tone of the on-wallpaper text while the wallpaper
 * shows under the bars, and the resolved surface theme while an opaque list scrim or sheet covers the top.
 *
 * The on-wallpaper roles are resolved against the dimmed wallpaper, so this must be called inside the home
 * [dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperDim]: a strong dim over a bright wallpaper then gets
 * light icons, as its text does, instead of the dark ones the bright wallpaper alone would ask for.
 *
 * Call from the home surface so it runs after [dev.sebesta.dastlauncher.theme.AppTheme]'s theme-based bars and
 * wins while Home is composed. No new permission: uses [android.app.WallpaperManager.getWallpaperColors] via
 * [DastTheme.wallpaperHint].
 */
@Composable
internal fun ApplyHomeSystemBars(opaqueTop: Boolean) {
    val activity = LocalActivity.current as? Activity ?: return
    val darkTextOnWallpaper = DastTheme.onWallpaperColors.onWallpaper.luminance() < LIGHT_LUMINANCE
    val surfaceIsLight = MaterialTheme.colorScheme.surface.luminance() > LIGHT_LUMINANCE
    val lightBarIcons = if (opaqueTop) surfaceIsLight else darkTextOnWallpaper
    SideEffect {
        val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
        controller.isAppearanceLightStatusBars = lightBarIcons
        controller.isAppearanceLightNavigationBars = lightBarIcons
    }
}

private const val LIGHT_LUMINANCE = 0.5f

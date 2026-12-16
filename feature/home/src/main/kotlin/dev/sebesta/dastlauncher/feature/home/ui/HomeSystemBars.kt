package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import dev.sebesta.dastlauncher.core.designsystem.systembars.RequestSystemBarBackdrop
import dev.sebesta.dastlauncher.core.designsystem.systembars.SystemBarBackdrop
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.effectiveWallpaperDim

/**
 * Tells the window what home draws behind the status and navigation bars: the wallpaper under the dim home draws (and
 * under the status bar the header scrim and its top scrim), or [cover] while the opaque list scrim covers home. A
 * popup or a sheet over home adds its own scrim to this (see
 * [dev.sebesta.dastlauncher.core.designsystem.systembars.registerSystemBarOverlay]), so the theme alone never decides
 * the icons: a light theme over a dark wallpaper keeps light icons, with or without a popup open (night lane, bug 3;
 * second emulator pass, bug 5).
 *
 * @param dim the user's home dim, from 0 to 1; the dim drawn may be stronger (see [effectiveWallpaperDim]).
 * @param statusBarScrim whether home draws its top scrim under the status bar.
 * @param cover the opaque colour over home, or null while the wallpaper shows.
 */
@Composable
internal fun ApplyHomeSystemBars(dim: Float, statusBarScrim: Boolean, cover: Color?) {
    val hint = DastTheme.wallpaperHint
    val colors = DastTheme.onWallpaperColors
    val backdrop = if (cover != null) {
        SystemBarBackdrop.overSurface(cover)
    } else {
        val topScrim = if (statusBarScrim) colors.topScrim else Color.Transparent
        SystemBarBackdrop.overWallpaper(
            hint = hint,
            dim = effectiveWallpaperDim(hint, dim),
            statusScrim = topScrim.compositeOver(colors.headerScrim),
        )
    }
    RequestSystemBarBackdrop(backdrop)
}

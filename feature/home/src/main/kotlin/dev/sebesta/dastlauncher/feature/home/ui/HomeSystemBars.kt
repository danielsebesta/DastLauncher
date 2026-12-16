package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import dev.sebesta.dastlauncher.core.designsystem.systembars.RequestSystemBarIcons
import dev.sebesta.dastlauncher.core.designsystem.systembars.SystemBarIcons
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.effectiveWallpaperDim

/**
 * Status-bar and navigation-bar icon tone for Home, each for what is behind that bar: the wallpaper under the dim home
 * draws (and under the status bar its top scrim), or [cover] while an opaque list scrim or a sheet covers home. The
 * theme alone never decides it, so a light theme over a dark wallpaper keeps light navigation icons (night lane, bug
 * 3). The window's theme applies the request; see
 * [dev.sebesta.dastlauncher.core.designsystem.systembars.SystemBarIconsHost].
 *
 * @param dim the user's home dim, from 0 to 1; the dim drawn may be stronger (see [effectiveWallpaperDim]).
 * @param statusBarScrim whether home draws its top scrim under the status bar.
 * @param cover the opaque colour over home, or null while the wallpaper shows.
 */
@Composable
internal fun ApplyHomeSystemBars(dim: Float, statusBarScrim: Boolean, cover: Color?) {
    val hint = DastTheme.wallpaperHint
    val topScrim = DastTheme.onWallpaperColors.topScrim
    val icons = if (cover != null) {
        SystemBarIcons.overSurface(cover)
    } else {
        SystemBarIcons.overWallpaper(
            hint = hint,
            dim = effectiveWallpaperDim(hint, dim),
            statusScrim = if (statusBarScrim) topScrim else Color.Transparent,
        )
    }
    RequestSystemBarIcons(icons)
}

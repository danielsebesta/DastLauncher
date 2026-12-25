package dev.sebesta.dastlauncher.core.designsystem.systembars

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.dimmedBackgrounds

@Immutable
data class SystemBarBackdrop(val statusBar: List<Color>, val navigationBar: List<Color>) {
    fun under(overlay: SystemBarOverlay): SystemBarBackdrop = SystemBarBackdrop(
        statusBar = statusBar.map { overlay.statusBar.compositeOver(it) },
        navigationBar = navigationBar.map { overlay.navigationBar.compositeOver(it) },
    )

    fun icons(): SystemBarIcons = SystemBarIcons(
        darkStatusBarIcons = darkIconsReadBetter(statusBar),
        darkNavigationBarIcons = darkIconsReadBetter(navigationBar),
    )

    companion object {
        fun overSurface(surface: Color): SystemBarBackdrop {
            val opaque = listOf(surface.copy(alpha = 1f))
            return SystemBarBackdrop(statusBar = opaque, navigationBar = opaque)
        }

        fun overWallpaper(hint: WallpaperHint, dim: Float, statusScrim: Color): SystemBarBackdrop {
            val unreportedDarkAreas = if (hint.supportsDarkText) emptyList() else listOf(Color.Black)
            val wallpaper = (dimmedBackgrounds(hint, dim) + unreportedDarkAreas).ifEmpty { listOf(Color.Black) }
            return SystemBarBackdrop(
                statusBar = wallpaper.map { statusScrim.compositeOver(it) },
                navigationBar = wallpaper,
            )
        }
    }
}

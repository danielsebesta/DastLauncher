package dev.sebesta.dastlauncher.core.designsystem.systembars

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.dimmedBackgrounds

/**
 * What a screen draws behind each system bar, as the opaque colours that may be there: one for a surface, each colour
 * the wallpaper reports for home. A popup or a sheet over the screen adds its [SystemBarOverlay] with [under], and
 * [icons] picks each bar's tone for the worst of its colours, so the theme alone never decides it (night lane, bugs
 * 3, 4 and the light-theme popup case of the second pass).
 */
@Immutable
data class SystemBarBackdrop(val statusBar: List<Color>, val navigationBar: List<Color>) {
    /** This backdrop with [overlay] drawn over each bar. */
    fun under(overlay: SystemBarOverlay): SystemBarBackdrop = SystemBarBackdrop(
        statusBar = statusBar.map { overlay.statusBar.compositeOver(it) },
        navigationBar = navigationBar.map { overlay.navigationBar.compositeOver(it) },
    )

    /** The icon tone that reads best over each bar's worst colour. */
    fun icons(): SystemBarIcons = SystemBarIcons(
        darkStatusBarIcons = darkIconsReadBetter(statusBar),
        darkNavigationBarIcons = darkIconsReadBetter(navigationBar),
    )

    companion object {
        /** Both bars over an opaque [surface], such as search or a list scrim. */
        fun overSurface(surface: Color): SystemBarBackdrop {
            val opaque = listOf(surface.copy(alpha = 1f))
            return SystemBarBackdrop(statusBar = opaque, navigationBar = opaque)
        }

        /**
         * Both bars over the wallpaper as home draws it: [hint]'s colours under a black overlay of [dim], and under
         * the status bar also the [statusScrim] home draws there (transparent when it draws none).
         */
        fun overWallpaper(hint: WallpaperHint, dim: Float, statusScrim: Color): SystemBarBackdrop {
            // A wallpaper that reports no colours gets light text on a scrim; read it as dark behind the bars too.
            val wallpaper = dimmedBackgrounds(hint, dim).ifEmpty { listOf(Color.Black) }
            return SystemBarBackdrop(
                statusBar = wallpaper.map { statusScrim.compositeOver(it) },
                navigationBar = wallpaper,
            )
        }
    }
}

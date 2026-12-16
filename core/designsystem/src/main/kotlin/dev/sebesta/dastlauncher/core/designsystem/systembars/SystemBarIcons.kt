package dev.sebesta.dastlauncher.core.designsystem.systembars

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.contrast
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.dimmedBackgrounds

// The tones the system draws its bar icons in: white, or a near-black grey.
private val LightIcon = Color.White
private val DarkIcon = Color(0xFF1F1F1F)

/**
 * The tone of the system's status-bar and navigation-bar icons, each chosen for what is actually behind that bar.
 *
 * @property darkStatusBarIcons dark icons in the status bar ("light status bar" appearance).
 * @property darkNavigationBarIcons dark icons in the navigation bar.
 */
@Immutable
data class SystemBarIcons(val darkStatusBarIcons: Boolean, val darkNavigationBarIcons: Boolean) {
    companion object {
        /** Both bars over an opaque [surface], such as search or a list scrim. */
        fun overSurface(surface: Color): SystemBarIcons {
            val dark = darkIconsReadBetter(listOf(surface.copy(alpha = 1f)))
            return SystemBarIcons(darkStatusBarIcons = dark, darkNavigationBarIcons = dark)
        }

        /**
         * Both bars over the wallpaper as home draws it: [hint]'s colours under a black overlay of [dim], and under
         * the status bar also the [statusScrim] home draws there (transparent when it draws none). The theme plays
         * no part: a light theme over a dark wallpaper still gets light icons (night lane, bugs 3 and 4).
         */
        fun overWallpaper(hint: WallpaperHint, dim: Float, statusScrim: Color): SystemBarIcons {
            // A wallpaper that reports no colours gets light text on a scrim; read it as dark behind the bars too.
            val wallpaper = dimmedBackgrounds(hint, dim).ifEmpty { listOf(Color.Black) }
            return SystemBarIcons(
                darkStatusBarIcons = darkIconsReadBetter(wallpaper.map { statusScrim.compositeOver(it) }),
                darkNavigationBarIcons = darkIconsReadBetter(wallpaper),
            )
        }

        /** The icons a theme gives when nothing on screen asks for others. */
        fun forTheme(darkTheme: Boolean): SystemBarIcons =
            SystemBarIcons(darkStatusBarIcons = !darkTheme, darkNavigationBarIcons = !darkTheme)
    }
}

/** Whether dark icons keep more contrast than light ones over the worst of [backdrops]. */
internal fun darkIconsReadBetter(backdrops: List<Color>): Boolean =
    backdrops.minOf { contrast(DarkIcon, it) } > backdrops.minOf { contrast(LightIcon, it) }

package dev.sebesta.dastlauncher.core.designsystem.systembars

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.contrast

// The tones the system draws its bar icons in: white, or a near-black grey.
private val LightIcon = Color.White
private val DarkIcon = Color(0xFF1F1F1F)

/**
 * The tone of the system's status-bar and navigation-bar icons, each chosen for what is actually behind that bar (see
 * [SystemBarBackdrop]).
 *
 * @property darkStatusBarIcons dark icons in the status bar ("light status bar" appearance).
 * @property darkNavigationBarIcons dark icons in the navigation bar.
 */
@Immutable
data class SystemBarIcons(val darkStatusBarIcons: Boolean, val darkNavigationBarIcons: Boolean) {
    companion object {
        /** The icons a theme gives when nothing on screen asks for others. */
        fun forTheme(darkTheme: Boolean): SystemBarIcons =
            SystemBarIcons(darkStatusBarIcons = !darkTheme, darkNavigationBarIcons = !darkTheme)
    }
}

/** Whether dark icons keep more contrast than light ones over the worst of [backdrops]. */
internal fun darkIconsReadBetter(backdrops: List<Color>): Boolean =
    backdrops.minOf { contrast(DarkIcon, it) } > backdrops.minOf { contrast(LightIcon, it) }

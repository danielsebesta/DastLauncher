package dev.sebesta.dastlauncher.core.designsystem.systembars

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.contrast

private val LightIcon = Color.White
private val DarkIcon = Color(0xFF1F1F1F)

@Immutable
data class SystemBarIcons(val darkStatusBarIcons: Boolean, val darkNavigationBarIcons: Boolean) {
    companion object {
        fun forTheme(darkTheme: Boolean): SystemBarIcons =
            SystemBarIcons(darkStatusBarIcons = !darkTheme, darkNavigationBarIcons = !darkTheme)
    }
}

internal fun darkIconsReadBetter(backdrops: List<Color>): Boolean =
    backdrops.minOf { contrast(DarkIcon, it) } > backdrops.minOf { contrast(LightIcon, it) }

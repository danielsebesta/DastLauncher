package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * What the system reports about the current wallpaper.
 *
 * @property colors the wallpaper's main colours, most prominent first; empty when the wallpaper reports none,
 *   as some live wallpapers do.
 * @property supportsDarkText the system's hint that dark text reads well on this wallpaper.
 */
@Immutable
data class WallpaperHint(
    val colors: List<Color>,
    val supportsDarkText: Boolean,
) {
    companion object {
        /** A wallpaper that reports no colours; content on it always gets the fixed scrim. */
        val NoColors = WallpaperHint(colors = emptyList(), supportsDarkText = false)
    }
}

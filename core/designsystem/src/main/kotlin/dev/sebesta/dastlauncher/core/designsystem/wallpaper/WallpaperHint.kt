package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class WallpaperHint(
    val colors: List<Color>,
    val supportsDarkText: Boolean,
) {
    companion object {
        val NoColors = WallpaperHint(colors = emptyList(), supportsDarkText = false)
    }
}

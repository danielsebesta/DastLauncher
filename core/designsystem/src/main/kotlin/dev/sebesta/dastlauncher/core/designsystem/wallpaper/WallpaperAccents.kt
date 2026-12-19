package dev.sebesta.dastlauncher.core.designsystem.wallpaper

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class WallpaperAccents(val accent: Color, val container: Color, val onContainer: Color) {
    companion object {
        val Unspecified = WallpaperAccents(Color.Unspecified, Color.Unspecified, Color.Unspecified)
    }
}

internal fun ColorScheme.wallpaperAccents() = WallpaperAccents(primary, primaryContainer, onPrimaryContainer)

internal fun OnWallpaperColors.withAccents(onLight: WallpaperAccents, onDark: WallpaperAccents): OnWallpaperColors =
    copy(lightWallpaperAccents = onLight, darkWallpaperAccents = onDark)

@file:Suppress("MagicNumber")

package dev.sebesta.dastlauncher.core.designsystem.preview

import androidx.compose.ui.graphics.Color
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint

internal enum class SampleWallpaper(val hint: WallpaperHint, val paint: List<Color>) {
    Light(
        hint = WallpaperHint(
            colors = listOf(Color(0xFFEDE3D1), Color(0xFFF6F1E8), Color(0xFFD3DEE6)),
            supportsDarkText = true,
        ),
    ),
    Dark(
        hint = WallpaperHint(
            colors = listOf(Color(0xFF1D2733), Color(0xFF2B3B4C), Color(0xFF10161E)),
            supportsDarkText = false,
        ),
    ),

    Busy(
        hint = WallpaperHint(
            colors = listOf(Color(0xFFD9785B), Color(0xFF3B4060), Color(0xFFF1CF92)),
            supportsDarkText = false,
        ),
    ),

    NoColors(
        hint = WallpaperHint.NoColors,
        paint = listOf(Color(0xFFFFFFFF), Color(0xFFBFE3F5), Color(0xFF1F4E79)),
    ),
    ;

    constructor(hint: WallpaperHint) : this(hint, hint.colors)
}

@file:Suppress("MagicNumber") // Sample colours, not tokens.

package dev.sebesta.dastlauncher.core.designsystem.preview

import androidx.compose.ui.graphics.Color
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint

/** Stand-in wallpapers for previews, the catalogue and screenshot tests. */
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

    /** Light and dark areas at once, so plain text cannot reach 4.5:1 and the scrim appears. */
    Busy(
        hint = WallpaperHint(
            colors = listOf(Color(0xFFD9785B), Color(0xFF3B4060), Color(0xFFF1CF92)),
            supportsDarkText = false,
        ),
    ),

    /** A live wallpaper that reports no colours: the fixed scrim. */
    NoColors(
        hint = WallpaperHint.NoColors,
        paint = listOf(Color(0xFFFFFFFF), Color(0xFFBFE3F5), Color(0xFF1F4E79)),
    ),
    ;

    constructor(hint: WallpaperHint) : this(hint, hint.colors)
}

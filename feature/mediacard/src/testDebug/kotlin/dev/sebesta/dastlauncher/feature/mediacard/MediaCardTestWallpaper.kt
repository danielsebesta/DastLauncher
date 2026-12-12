@file:Suppress("MagicNumber") // Sample wallpaper colours, not tokens. Test-only (F-20).

package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.ui.graphics.Color
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint

/** Stand-in wallpapers for the media card screenshots, so the on-wallpaper roles (and scrim) are real ones. */
internal enum class MediaCardTestWallpaper(val hint: WallpaperHint, val paint: List<Color>) {
    /** Pale and even: dark text reaches 4.5:1, so no scrim is needed. */
    Light(
        hint = WallpaperHint(
            colors = listOf(Color(0xFFF4EBDA), Color(0xFFE7EFF5), Color(0xFFDCCDB6)),
            supportsDarkText = true,
        ),
    ),

    /** Dark and even: light text reaches 4.5:1, so no scrim is needed. */
    Dark(
        hint = WallpaperHint(
            colors = listOf(Color(0xFF1B2530), Color(0xFF243447), Color(0xFF0E141B)),
            supportsDarkText = false,
        ),
    ),

    /** Light and dark areas at once, so plain text cannot reach 4.5:1 and the scrim has to appear. */
    Busy(
        hint = WallpaperHint(
            colors = listOf(Color(0xFFD4703F), Color(0xFF3A4A6B), Color(0xFFE8C97A)),
            supportsDarkText = false,
        ),
    ),
    ;

    constructor(hint: WallpaperHint) : this(hint, hint.colors)
}

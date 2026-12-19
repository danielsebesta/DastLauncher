@file:Suppress("MagicNumber")

package dev.sebesta.dastlauncher.feature.glance.preview

import androidx.compose.ui.graphics.Color
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint

internal enum class GlancePreviewWallpaper(val hint: WallpaperHint, val paint: List<Color>) {
    Light(
        hint = WallpaperHint(
            colors = listOf(Color(0xFFF4EBDA), Color(0xFFE7EFF5), Color(0xFFDCCDB6)),
            supportsDarkText = true,
        ),
    ),

    Dark(
        hint = WallpaperHint(
            colors = listOf(Color(0xFF1B2530), Color(0xFF243447), Color(0xFF0E141B)),
            supportsDarkText = false,
        ),
    ),

    Busy(
        hint = WallpaperHint(
            colors = listOf(Color(0xFFD4703F), Color(0xFF3A4A6B), Color(0xFFE8C97A)),
            supportsDarkText = false,
        ),
    ),
    ;

    constructor(hint: WallpaperHint) : this(hint, hint.colors)
}

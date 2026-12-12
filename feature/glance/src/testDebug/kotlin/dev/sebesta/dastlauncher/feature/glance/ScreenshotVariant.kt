package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.feature.glance.preview.GlancePreviewWallpaper

/**
 * The conditions every header state is recorded in: light, dark, 200 % font scale, right to left, and a busy
 * wallpaper whose contrast is under 4.5:1, where only the text shadow lifts the header.
 */
internal enum class ScreenshotVariant(
    val darkTheme: Boolean,
    val fontScale: Float,
    val layoutDirection: LayoutDirection,
    val wallpaper: GlancePreviewWallpaper,
) {
    Light(
        darkTheme = false,
        fontScale = 1f,
        layoutDirection = LayoutDirection.Ltr,
        wallpaper = GlancePreviewWallpaper.Light,
    ),
    Dark(
        darkTheme = true,
        fontScale = 1f,
        layoutDirection = LayoutDirection.Ltr,
        wallpaper = GlancePreviewWallpaper.Dark,
    ),
    FontScale200(
        darkTheme = false,
        fontScale = 2f,
        layoutDirection = LayoutDirection.Ltr,
        wallpaper = GlancePreviewWallpaper.Light,
    ),
    Rtl(
        darkTheme = false,
        fontScale = 1f,
        layoutDirection = LayoutDirection.Rtl,
        wallpaper = GlancePreviewWallpaper.Light,
    ),
    LowContrast(
        darkTheme = false,
        fontScale = 1f,
        layoutDirection = LayoutDirection.Ltr,
        wallpaper = GlancePreviewWallpaper.Busy,
    ),
}

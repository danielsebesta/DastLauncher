package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.ui.unit.LayoutDirection

/**
 * The conditions every media card state is recorded in: light, dark, 200 % font scale, right to left, and a
 * wallpaper whose contrast is under 4.5:1, which is what makes the container scrim appear.
 */
internal enum class ScreenshotVariant(
    val darkTheme: Boolean,
    val fontScale: Float,
    val layoutDirection: LayoutDirection,
    val wallpaper: MediaCardTestWallpaper,
) {
    Light(
        darkTheme = false,
        fontScale = 1f,
        layoutDirection = LayoutDirection.Ltr,
        wallpaper = MediaCardTestWallpaper.Light,
    ),
    Dark(
        darkTheme = true,
        fontScale = 1f,
        layoutDirection = LayoutDirection.Ltr,
        wallpaper = MediaCardTestWallpaper.Dark,
    ),
    FontScale200(
        darkTheme = false,
        fontScale = 2f,
        layoutDirection = LayoutDirection.Ltr,
        wallpaper = MediaCardTestWallpaper.Light,
    ),
    Rtl(
        darkTheme = false,
        fontScale = 1f,
        layoutDirection = LayoutDirection.Rtl,
        wallpaper = MediaCardTestWallpaper.Light,
    ),
    LowContrast(
        darkTheme = false,
        fontScale = 1f,
        layoutDirection = LayoutDirection.Ltr,
        wallpaper = MediaCardTestWallpaper.Busy,
    ),
}

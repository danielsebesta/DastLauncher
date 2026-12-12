@file:Suppress("MagicNumber") // Sample wallpaper colours, not tokens.

package dev.sebesta.dastlauncher.feature.home

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.LayoutDirection
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint

private val LightWallpaper = WallpaperHint(listOf(Color(0xFFF4EBDA), Color(0xFFE7EFF5)), supportsDarkText = true)
private val DarkWallpaper = WallpaperHint(listOf(Color(0xFF1B2530), Color(0xFF0E141B)), supportsDarkText = false)

/** The conditions every screen state is recorded in. */
internal enum class ScreenshotVariant(
    val darkTheme: Boolean,
    val fontScale: Float,
    val layoutDirection: LayoutDirection,
    val pitchBlack: Boolean = false,
) {
    Light(darkTheme = false, fontScale = 1f, layoutDirection = LayoutDirection.Ltr),
    Dark(darkTheme = true, fontScale = 1f, layoutDirection = LayoutDirection.Ltr),
    FontScale200(darkTheme = false, fontScale = 2f, layoutDirection = LayoutDirection.Ltr),
    Rtl(darkTheme = false, fontScale = 1f, layoutDirection = LayoutDirection.Rtl),

    /** The pure black theme: only the open A to Z list is recorded in it, where its surfaces would show. */
    PureBlack(darkTheme = true, fontScale = 1f, layoutDirection = LayoutDirection.Ltr, pitchBlack = true),
    ;

    /** What the system reports about the wallpaper under the variant: pale in the light ones, dark in the dark one. */
    val wallpaper: WallpaperHint get() = if (darkTheme) DarkWallpaper else LightWallpaper

    /** Pure black is for OLED screens, so its stand-in wallpaper is black too. */
    val wallpaperPaint: Color get() = if (pitchBlack) Color.Black else wallpaper.colors.first()
}

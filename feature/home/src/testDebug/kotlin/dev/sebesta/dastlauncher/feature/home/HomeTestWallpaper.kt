@file:Suppress("MagicNumber") // Sample wallpaper colours, not tokens.

package dev.sebesta.dastlauncher.feature.home

import androidx.compose.ui.graphics.Color
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant

private val LightWallpaper = WallpaperHint(listOf(Color(0xFFF4EBDA), Color(0xFFE7EFF5)), supportsDarkText = true)
private val DarkWallpaper = WallpaperHint(listOf(Color(0xFF1B2530), Color(0xFF0E141B)), supportsDarkText = false)

/** What the system reports about the wallpaper under the variant: pale in the light ones, dark in the dark one. */
internal val ScreenshotVariant.wallpaper: WallpaperHint get() = if (darkTheme) DarkWallpaper else LightWallpaper

/** Pure black is for OLED screens, so its stand-in wallpaper is black too. */
internal val ScreenshotVariant.wallpaperPaint: Color get() = if (pitchBlack) Color.Black else wallpaper.colors.first()

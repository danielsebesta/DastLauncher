package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

/**
 * The colour of text and glyphs drawn on the wallpaper. It follows the wallpaper's brightness, not the theme: light
 * text on a dark wallpaper and dark text on a light one (customisation spec rules 9 and 47 to 50).
 */
@Composable
internal fun onWallpaper(): Color = DastTheme.onWallpaperColors.onWallpaper

@Composable
internal fun onWallpaperVariant(): Color = DastTheme.onWallpaperColors.onWallpaperVariant

/** [this] with the on-wallpaper shadow, for text that sits directly on the wallpaper. */
@Composable
internal fun TextStyle.onWallpaperShadow(): TextStyle = DastTheme.onWallpaperColors.shadowed(this)

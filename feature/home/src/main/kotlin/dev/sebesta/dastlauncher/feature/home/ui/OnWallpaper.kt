package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * The colour of text and glyphs drawn on the wallpaper. This is a stand-in for the on-wallpaper roles of the design
 * system; swapping it there changes every use at once.
 */
@Composable
internal fun onWallpaper(): Color = MaterialTheme.colorScheme.onSurface

@Composable
internal fun onWallpaperVariant(): Color = MaterialTheme.colorScheme.onSurfaceVariant

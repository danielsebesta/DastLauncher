package dev.sebesta.dastlauncher.feature.glance.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush

/** Paints a [GlancePreviewWallpaper] behind [content], standing in for the device's wallpaper. */
@Composable
internal fun WallpaperBackground(
    wallpaper: GlancePreviewWallpaper,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier.background(Brush.linearGradient(wallpaper.paint))) { content() }
}

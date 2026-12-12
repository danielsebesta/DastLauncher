package dev.sebesta.dastlauncher.core.designsystem.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush

/** Paints a [SampleWallpaper] behind [content], standing in for the real wallpaper. */
@Composable
internal fun WallpaperBackground(
    wallpaper: SampleWallpaper,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier.background(Brush.linearGradient(wallpaper.paint))) { content() }
}

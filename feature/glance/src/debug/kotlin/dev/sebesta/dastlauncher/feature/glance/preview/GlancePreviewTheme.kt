package dev.sebesta.dastlauncher.feature.glance.preview

import androidx.compose.runtime.Composable
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor

@Composable
internal fun GlancePreviewTheme(
    wallpaper: GlancePreviewWallpaper = GlancePreviewWallpaper.Light,
    darkTheme: Boolean = wallpaper == GlancePreviewWallpaper.Dark,
    content: @Composable () -> Unit,
) {
    DastLauncherTheme(
        darkTheme = darkTheme,
        colorSource = ColorSource.Seed(DefaultSeedColor),
        wallpaper = wallpaper.hint,
        reducedMotion = false,
    ) {
        WallpaperBackground(wallpaper, content = content)
    }
}

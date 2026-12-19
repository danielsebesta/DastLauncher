package dev.sebesta.dastlauncher.feature.mediacard.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint

@Composable
internal fun MediaCardPreviewTheme(
    darkTheme: Boolean = false,
    wallpaper: WallpaperHint = WallpaperHint.NoColors,
    seedColor: Color = DefaultSeedColor,
    content: @Composable () -> Unit,
) {
    DastLauncherTheme(
        darkTheme = darkTheme,
        colorSource = ColorSource.Seed(seedColor),
        wallpaper = wallpaper,
        reducedMotion = false,
        content = content,
    )
}

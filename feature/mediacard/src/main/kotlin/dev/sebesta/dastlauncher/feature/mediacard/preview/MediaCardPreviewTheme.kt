package dev.sebesta.dastlauncher.feature.mediacard.preview

import androidx.compose.runtime.Composable
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint

/**
 * The theme for the media card's previews and screenshot tests. Takes the dark flag and a wallpaper hint so tests
 * can drive the on-wallpaper roles; raw test wallpaper colours stay in `src/testDebug` (F-20).
 */
@Composable
internal fun MediaCardPreviewTheme(
    darkTheme: Boolean = false,
    wallpaper: WallpaperHint = WallpaperHint.NoColors,
    content: @Composable () -> Unit,
) {
    DastLauncherTheme(
        darkTheme = darkTheme,
        colorSource = ColorSource.Seed(DefaultSeedColor),
        wallpaper = wallpaper,
        reducedMotion = false,
        content = content,
    )
}

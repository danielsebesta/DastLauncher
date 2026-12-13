package dev.sebesta.dastlauncher.feature.mediacard.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint

/**
 * The theme for the media card's previews and screenshot tests. Takes the dark flag and a wallpaper hint so tests
 * can drive the on-wallpaper roles; raw test wallpaper colours stay in `src/testDebug` (F-20).
 *
 * @param seedColor the seed the scheme is generated from; [DefaultSeedColor] unless a screenshot test records a
 * seed-colour variant, so every existing caller renders exactly as before.
 */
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

package dev.sebesta.dastlauncher.feature.settings.preview

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint

/** The theme for previews and screenshot tests: seeded colours, so that the output is the same on every machine. */
@Composable
internal fun SettingsPreviewTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    DastLauncherTheme(
        darkTheme = darkTheme,
        colorSource = ColorSource.Seed(DefaultSeedColor),
        wallpaper = WallpaperHint.NoColors,
        reducedMotion = false,
        content = content,
    )
}

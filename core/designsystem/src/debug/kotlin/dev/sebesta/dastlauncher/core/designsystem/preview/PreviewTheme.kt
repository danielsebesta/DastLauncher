package dev.sebesta.dastlauncher.core.designsystem.preview

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor

@Composable
internal fun PreviewTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    wallpaper: SampleWallpaper = if (darkTheme) SampleWallpaper.Dark else SampleWallpaper.Light,
    pitchBlack: Boolean = false,
    seedColor: Color = DefaultSeedColor,
    content: @Composable () -> Unit,
) {
    DastLauncherTheme(
        darkTheme = darkTheme,
        colorSource = ColorSource.Seed(seedColor),
        pitchBlack = pitchBlack,
        wallpaper = wallpaper.hint,
        reducedMotion = false,
    ) {
        CompositionLocalProvider(
            LocalSampleWallpaper provides wallpaper,
            LocalPreviewDarkTheme provides darkTheme,
            content = content,
        )
    }
}

internal val LocalSampleWallpaper = staticCompositionLocalOf { SampleWallpaper.Light }

internal val LocalPreviewDarkTheme = staticCompositionLocalOf { false }

package dev.sebesta.dastlauncher.core.designsystem.preview

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import dev.sebesta.dastlauncher.core.designsystem.theme.ColorSource
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DefaultSeedColor

/**
 * The theme for previews, the catalogue and screenshot tests: seeded colours instead of the platform's dynamic
 * ones, and a sample wallpaper instead of the real one, so the output is the same on every machine.
 *
 * @param seedColor the seed the scheme is generated from; [DefaultSeedColor] unless a screenshot test records a
 * seed-colour variant, so every existing caller renders exactly as before.
 */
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

/** The sample wallpaper the surrounding [PreviewTheme] resolved its on-wallpaper roles for. */
internal val LocalSampleWallpaper = staticCompositionLocalOf { SampleWallpaper.Light }

/** Whether the surrounding [PreviewTheme] is dark, for specimens that nest their own theme. */
internal val LocalPreviewDarkTheme = staticCompositionLocalOf { false }

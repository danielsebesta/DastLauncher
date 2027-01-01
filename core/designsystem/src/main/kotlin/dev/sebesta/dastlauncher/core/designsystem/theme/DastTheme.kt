package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.OnWallpaperColors
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.resolveOnWallpaperColors

object DastTheme {
    val onWallpaperColors: OnWallpaperColors
        @Composable @ReadOnlyComposable
        get() = LocalOnWallpaperColors.current

    val hapticsEnabled: Boolean
        @Composable @ReadOnlyComposable
        get() = LocalHapticsEnabled.current

    val listDensity: ListDensity
        @Composable @ReadOnlyComposable
        get() = LocalListDensity.current

    val reducedMotion: Boolean
        @Composable @ReadOnlyComposable
        get() = LocalReducedMotion.current

    val reducedEffects: Boolean
        @Composable @ReadOnlyComposable
        get() = LocalReducedEffects.current

    val monochrome: Boolean
        @Composable @ReadOnlyComposable
        get() = LocalMonochrome.current

    val wallpaperHint: WallpaperHint
        @Composable @ReadOnlyComposable
        get() = LocalWallpaperHint.current
}

internal val LocalOnWallpaperColors = staticCompositionLocalOf {
    resolveOnWallpaperColors(WallpaperHint.NoColors, dim = 0f)
}

val LocalWallpaperHint = staticCompositionLocalOf { WallpaperHint.NoColors }

internal val LocalHapticsEnabled = staticCompositionLocalOf { true }

internal val LocalListDensity = staticCompositionLocalOf { ListDensity.Normal }

internal val LocalReducedMotion = staticCompositionLocalOf { false }

internal val LocalReducedEffects = staticCompositionLocalOf { false }

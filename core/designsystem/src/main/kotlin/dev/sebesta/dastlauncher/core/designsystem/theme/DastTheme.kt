package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.OnWallpaperColors
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.resolveOnWallpaperColors

internal const val WALLPAPER_CARD_CONTAINER_ALPHA = 0.80f

object DastTheme {
    val onWallpaperColors: OnWallpaperColors
        @Composable @ReadOnlyComposable
        get() = LocalOnWallpaperColors.current

    val wallpaperCardContainerColor: Color
        @Composable @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = WALLPAPER_CARD_CONTAINER_ALPHA)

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

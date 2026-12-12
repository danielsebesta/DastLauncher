package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.OnWallpaperColors
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.resolveOnWallpaperColors

/** DastLauncher's additions to [androidx.compose.material3.MaterialTheme]. */
object DastTheme {
    /** Colour roles for content drawn straight on the wallpaper. */
    val onWallpaperColors: OnWallpaperColors
        @Composable @ReadOnlyComposable
        get() = LocalOnWallpaperColors.current

    /** True when the system's animations are off; custom physics must settle at once. */
    val reducedMotion: Boolean
        @Composable @ReadOnlyComposable
        get() = LocalReducedMotion.current
}

internal val LocalOnWallpaperColors = staticCompositionLocalOf {
    resolveOnWallpaperColors(WallpaperHint.NoColors, dim = 0f)
}

internal val LocalReducedMotion = staticCompositionLocalOf { false }

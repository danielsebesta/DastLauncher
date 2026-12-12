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

    /**
     * True while battery saver is on: heavy effects pause or shrink (the rail wave is halved; a return pulse or a
     * wallpaper zoom must not run). Unlike [reducedMotion] it does not stop motion that carries meaning.
     */
    val reducedEffects: Boolean
        @Composable @ReadOnlyComposable
        get() = LocalReducedEffects.current
}

internal val LocalOnWallpaperColors = staticCompositionLocalOf {
    resolveOnWallpaperColors(WallpaperHint.NoColors, dim = 0f)
}

internal val LocalWallpaperHint = staticCompositionLocalOf { WallpaperHint.NoColors }

internal val LocalReducedMotion = staticCompositionLocalOf { false }

internal val LocalReducedEffects = staticCompositionLocalOf { false }

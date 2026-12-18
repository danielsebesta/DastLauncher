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

/** DastLauncher's additions to [androidx.compose.material3.MaterialTheme]. */
object DastTheme {
    /** Colour roles for content drawn straight on the wallpaper. */
    val onWallpaperColors: OnWallpaperColors
        @Composable @ReadOnlyComposable
        get() = LocalOnWallpaperColors.current

    /**
     * Translucent container colour (~80 % `surfaceContainer`) for cards over the home wallpaper, such as
     * onboarding and setup cards. Pair text inside with surface roles (`onSurface`, `onSurfaceVariant`)
     * rather than [onWallpaperColors], or wrap with
     * [dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperCardSurface].
     */
    val wallpaperCardContainerColor: Color
        @Composable @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = WALLPAPER_CARD_CONTAINER_ALPHA)

    /**
     * True while the launcher's own haptic patterns may play (see
     * [dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic]). The system's touch-haptics setting
     * still applies on top of this; turning this off silences only DastLauncher's ticks, never the platform's.
     */
    val hapticsEnabled: Boolean
        @Composable @ReadOnlyComposable
        get() = LocalHapticsEnabled.current

    /** The list density preset the rows are drawn at; [ListDensity.Normal] is the long-standing pitch. */
    val listDensity: ListDensity
        @Composable @ReadOnlyComposable
        get() = LocalListDensity.current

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

    /** The home-screen wallpaper colour hint, used for contrast and system-bar icon appearance on Home. */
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

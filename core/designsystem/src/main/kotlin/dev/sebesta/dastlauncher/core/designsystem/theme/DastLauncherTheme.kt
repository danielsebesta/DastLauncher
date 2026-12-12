package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import dev.sebesta.dastlauncher.core.designsystem.motion.motionSchemeFor
import dev.sebesta.dastlauncher.core.designsystem.motion.rememberReducedMotion
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.rememberWallpaperHint
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.resolveOnWallpaperColors

/**
 * The theme for every DastLauncher screen.
 *
 * The motion scheme is the standard one: the expressive scheme is opted into per moment with
 * [dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion].
 *
 * @param colorSource where the accent colours come from.
 * @param pitchBlack makes the lowest dark surfaces black; ignored in the light theme.
 * @param wallpaper the wallpaper's colours, used for the on-wallpaper roles and, below API 31, as the seed.
 * @param wallpaperDim the black overlay the user puts over the wallpaper, from 0 to 1.
 * @param reducedMotion true while the system's animations are off.
 */
@Composable
fun DastLauncherTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colorSource: ColorSource = ColorSource.Wallpaper,
    pitchBlack: Boolean = false,
    wallpaper: WallpaperHint = rememberWallpaperHint(),
    wallpaperDim: Float = 0f,
    reducedMotion: Boolean = rememberReducedMotion(),
    content: @Composable () -> Unit,
) {
    val colorScheme = rememberDastColorScheme(
        colorSource = colorSource,
        darkTheme = darkTheme,
        pitchBlack = pitchBlack,
        wallpaperSeed = wallpaper.colors.firstOrNull(),
    )
    val onWallpaperColors = remember(wallpaper, wallpaperDim) { resolveOnWallpaperColors(wallpaper, wallpaperDim) }
    CompositionLocalProvider(
        LocalOnWallpaperColors provides onWallpaperColors,
        LocalReducedMotion provides reducedMotion,
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = motionSchemeFor(expressive = false, reducedMotion = reducedMotion),
            shapes = DastShapes,
            typography = DastTypography,
            content = content,
        )
    }
}

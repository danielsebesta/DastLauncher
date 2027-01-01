package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import dev.sebesta.dastlauncher.core.designsystem.focus.ProvideFocusRingIndication
import dev.sebesta.dastlauncher.core.designsystem.motion.ProvideSpringOverscroll
import dev.sebesta.dastlauncher.core.designsystem.motion.motionSchemeFor
import dev.sebesta.dastlauncher.core.designsystem.motion.rememberReducedMotion
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.rememberWallpaperHint
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.resolveOnWallpaperColors
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.wallpaperAccents
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.withAccents

@Composable
fun DastLauncherTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colorSource: ColorSource = ColorSource.Wallpaper,
    pitchBlack: Boolean = false,
    font: LauncherFont = LauncherFont.Allo,
    fontSize: FontSize = FontSize.Default,
    wallpaper: WallpaperHint = rememberWallpaperHint(),
    wallpaperDim: Float = 0f,
    reducedMotion: Boolean = rememberReducedMotion(),
    reducedEffects: Boolean = false,
    hapticsEnabled: Boolean = true,
    listDensity: ListDensity = ListDensity.Normal,
    monochrome: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = rememberDastColorScheme(
        colorSource = colorSource,
        darkTheme = darkTheme,
        pitchBlack = pitchBlack,
        wallpaperSeed = wallpaper.colors.firstOrNull(),
        monochrome = monochrome,
    )
    val customFontFile = CustomFontState.file
    val typography = remember(font, fontSize, customFontFile) {
        dastTypography(font, fontSize, customFontFile)
    }
    val seed = wallpaper.colors.firstOrNull()
    val lightScheme = rememberDastColorScheme(
        colorSource,
        darkTheme = false,
        pitchBlack = false,
        wallpaperSeed = seed,
        monochrome = monochrome,
    )
    val darkScheme = rememberDastColorScheme(
        colorSource,
        darkTheme = true,
        pitchBlack = false,
        wallpaperSeed = seed,
        monochrome = monochrome,
    )
    val density = LocalDensity.current.density
    val onWallpaperColors = remember(wallpaper, wallpaperDim, density, lightScheme, darkScheme) {
        resolveOnWallpaperColors(wallpaper, wallpaperDim, density)
            .withAccents(onLight = lightScheme.wallpaperAccents(), onDark = darkScheme.wallpaperAccents())
    }
    CompositionLocalProvider(
        LocalOnWallpaperColors provides onWallpaperColors,
        LocalWallpaperHint provides wallpaper,
        LocalReducedMotion provides reducedMotion,
        LocalReducedEffects provides reducedEffects,
        LocalHapticsEnabled provides hapticsEnabled,
        LocalListDensity provides listDensity,
        LocalMonochrome provides monochrome,
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = motionSchemeFor(expressive = false, reducedMotion = reducedMotion),
            shapes = DastShapes,
            typography = typography,
        ) {
            ProvideSpringOverscroll {
                ProvideFocusRingIndication { MonochromeContentColor(monochrome, content) }
            }
        }
    }
}

@Composable
fun DastLauncherTheme(
    themeMode: ThemeMode,
    pitchBlack: Boolean = false,
    font: LauncherFont = LauncherFont.Allo,
    fontSize: FontSize = FontSize.Default,
    colorSource: ColorSource = ColorSource.Wallpaper,
    wallpaper: WallpaperHint = rememberWallpaperHint(),
    wallpaperDim: Float = 0f,
    hapticsEnabled: Boolean = true,
    listDensity: ListDensity = ListDensity.Normal,
    monochrome: Boolean = false,
    content: @Composable () -> Unit,
) {
    val powerSave by rememberPowerSaveMode()
    val resolved = resolveTheme(
        mode = themeMode,
        systemDark = isSystemInDarkTheme(),
        powerSave = powerSave,
        pitchBlack = pitchBlack,
    )
    DastLauncherTheme(
        darkTheme = resolved.darkTheme,
        colorSource = colorSource,
        pitchBlack = resolved.pitchBlack,
        font = font,
        fontSize = fontSize,
        wallpaper = wallpaper,
        wallpaperDim = wallpaperDim,
        reducedEffects = resolved.reducedEffects,
        hapticsEnabled = hapticsEnabled,
        listDensity = listDensity,
        monochrome = monochrome,
        content = content,
    )
}

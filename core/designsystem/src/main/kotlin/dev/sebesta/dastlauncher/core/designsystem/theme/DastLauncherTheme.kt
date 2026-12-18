package dev.sebesta.dastlauncher.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import dev.sebesta.dastlauncher.core.designsystem.focus.ProvideFocusRingIndication
import dev.sebesta.dastlauncher.core.designsystem.motion.motionSchemeFor
import dev.sebesta.dastlauncher.core.designsystem.motion.rememberReducedMotion
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.WallpaperHint
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.rememberWallpaperHint
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.resolveOnWallpaperColors
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.wallpaperAccents
import dev.sebesta.dastlauncher.core.designsystem.wallpaper.withAccents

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
 * @param reducedEffects true while battery saver is on; see [DastTheme.reducedEffects].
 * @param font the family to draw in (parity C7): the default bundled Allo, the alternative bundled Plus Jakarta
 *   Sans, or the platform font.
 * @param fontSize the launcher's own text size, multiplied into the type scale (parity C7).
 * @param hapticsEnabled false silences the launcher's own haptic patterns; see [DastTheme.hapticsEnabled].
 * @param listDensity the row pitch preset; see [ListDensity].
 *
 * A font file the user picked in settings wins over [font]; the settings store publishes it through
 * [CustomFontState].
 */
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
    content: @Composable () -> Unit,
) {
    val colorScheme = rememberDastColorScheme(
        colorSource = colorSource,
        darkTheme = darkTheme,
        pitchBlack = pitchBlack,
        wallpaperSeed = wallpaper.colors.firstOrNull(),
    )
    val customFontFile = CustomFontState.file
    val typography = remember(font, fontSize, customFontFile) {
        dastTypography(font, fontSize, customFontFile)
    }
    val seed = wallpaper.colors.firstOrNull()
    // Both brightnesses of the accent source, so content on the wallpaper follows the wallpaper rather than the theme.
    val lightScheme = rememberDastColorScheme(colorSource, darkTheme = false, pitchBlack = false, wallpaperSeed = seed)
    val darkScheme = rememberDastColorScheme(colorSource, darkTheme = true, pitchBlack = false, wallpaperSeed = seed)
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
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = motionSchemeFor(expressive = false, reducedMotion = reducedMotion),
            shapes = DastShapes,
            typography = typography,
        ) {
            ProvideFocusRingIndication(content)
        }
    }
}

/**
 * The theme for one [ThemeMode]: the platform's night mode and battery saver are read here and resolved by
 * [resolveTheme], so the screens below only see the result.
 */
@Composable
fun DastLauncherTheme(
    themeMode: ThemeMode,
    font: LauncherFont = LauncherFont.Allo,
    fontSize: FontSize = FontSize.Default,
    colorSource: ColorSource = ColorSource.Wallpaper,
    wallpaper: WallpaperHint = rememberWallpaperHint(),
    wallpaperDim: Float = 0f,
    hapticsEnabled: Boolean = true,
    listDensity: ListDensity = ListDensity.Normal,
    content: @Composable () -> Unit,
) {
    val powerSave by rememberPowerSaveMode()
    val resolved = resolveTheme(themeMode, systemDark = isSystemInDarkTheme(), powerSave = powerSave)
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
        content = content,
    )
}

package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode

/**
 * How DastLauncher looks (customisation spec section 4). Feature screens never read this: the theme applies it.
 *
 * The theme is the design system's [ThemeMode], kept by `:core:datastore`; [ThemeMode.PureBlack] is the black
 * background choice, so there is no second switch to keep in step with it.
 *
 * @param wallpaperDimPercent how much black is drawn between the wallpaper and home, from 0 to
 *   [MAX_WALLPAPER_DIM_PERCENT] in steps of [WALLPAPER_DIM_STEP_PERCENT] (customisation spec rule 46).
 */
data class AppearanceSettings(
    val theme: ThemeMode = ThemeMode.System,
    val accent: AccentSource = AccentSource.Wallpaper,
    val wallpaperDimPercent: Int = 0,
) {
    /** Whether the lowest dark surfaces are black: the [ThemeMode.PureBlack] theme. */
    val pitchBlack: Boolean get() = theme == ThemeMode.PureBlack

    companion object {
        const val MAX_WALLPAPER_DIM_PERCENT = 80
        const val WALLPAPER_DIM_STEP_PERCENT = 5
    }
}

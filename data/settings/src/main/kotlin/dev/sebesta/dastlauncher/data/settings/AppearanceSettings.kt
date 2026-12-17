package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.datastore.HomeSettings as StoredHomeSettings

/**
 * How DastLauncher looks (customisation spec section 4). Feature screens never read this: the theme applies it.
 *
 * The theme is the design system's [ThemeMode], kept by `:core:datastore`; [ThemeMode.PureBlack] is the black
 * background choice, so there is no second switch to keep in step with it.
 *
 * @param homeDimPercent how much black is drawn between the wallpaper and home, from 0 to
 *   [MAX_HOME_DIM_PERCENT] in steps of [HOME_DIM_STEP_PERCENT] (customisation spec rule 46, slider steps only).
 *   This is the one dim: the value `:core:datastore` has always kept for home ([StoredHomeSettings.homeDimPercent]),
 *   so an install that predates the slider keeps its dim and its shipped default instead of falling to the
 *   slider's own 0 %.
 * @param iconShape the shape every app icon is cut to; [AppIconShape.System] (the device's own mask) until the user
 *   chooses one. Kept by `:core:datastore` under its stable key, like the theme.
 * @param font the family every screen is drawn in (parity C7): the default bundled Allo, the alternative bundled
 *   Plus Jakarta Sans, or the platform font. The system choice is kept by `:core:datastore` beside the theme and the
 *   bundled one in this module's store; the theme reads the result from here, never from the stores directly.
 * @param fontSize the launcher's own text size (parity C7): a step that multiplies the type scale, on top of the
 *   system font scale. Stored here under the backup name, like the themed-icons switch.
 * @param themedIcons true draws an app's monochrome layer as a tinted glyph where the app offers one (customisation
 *   spec rule 20, off by default); apps without one keep their colour icon. Stored here under the backup name.
 * @param iconTweaks the rework applied to every icon: a derived themed glyph, a contrast boost and inversion.
 * @param customFont the font file the user picked (parity C8); while set it wins over [font]. It is
 *   emitted only while the stored file still exists, so a missing file reads as the bundled or system choice.
 */
data class AppearanceSettings(
    val theme: ThemeMode = ThemeMode.System,
    val accent: AccentSource = AccentSource.Wallpaper,
    val homeDimPercent: Int = StoredHomeSettings.DEFAULT_DIM_PERCENT,
    val iconShape: AppIconShape = AppIconShape.System,
    val font: LauncherFont = LauncherFont.Allo,
    val fontSize: FontSize = FontSize.Default,
    val themedIcons: Boolean = false,
    val materialSymbolsDefault: Boolean = false,
    val unknownAppIconFallback: UnknownAppIconFallback = UnknownAppIconFallback.Default,
    val iconTweaks: IconTweaks = IconTweaks(),
    val customFont: CustomFont? = null,
) {
    /** Whether the lowest dark surfaces are black: the [ThemeMode.PureBlack] theme. */
    val pitchBlack: Boolean get() = theme == ThemeMode.PureBlack

    companion object {
        const val MAX_HOME_DIM_PERCENT = StoredHomeSettings.MAX_DIM_PERCENT
        const val HOME_DIM_STEP_PERCENT = 5
    }
}

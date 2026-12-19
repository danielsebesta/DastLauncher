package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.datastore.HomeSettings as StoredHomeSettings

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
    val pitchBlack: Boolean get() = theme == ThemeMode.PureBlack

    companion object {
        const val MAX_HOME_DIM_PERCENT = StoredHomeSettings.MAX_DIM_PERCENT
        const val HOME_DIM_STEP_PERCENT = 5
    }
}

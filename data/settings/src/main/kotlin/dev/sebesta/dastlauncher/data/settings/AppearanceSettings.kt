package dev.sebesta.dastlauncher.data.settings

import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.designsystem.theme.ListDensity
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.core.datastore.HomeSettings as StoredHomeSettings

data class AppearanceSettings(
    val theme: ThemeMode = ThemeMode.System,
    val pitchBlack: Boolean = false,
    val homeDimPercent: Int = StoredHomeSettings.DEFAULT_DIM_PERCENT,
    val iconShape: AppIconShape = AppIconShape.System,
    val font: LauncherFont = LauncherFont.Allo,
    val fontSize: FontSize = FontSize.Default,
    val originalIcons: Boolean = false,
    val iconTweaks: IconTweaks = IconTweaks(),
    val customFont: CustomFont? = null,
    val importedFont: CustomFont? = customFont,
    val listDensity: ListDensity = ListDensity.Normal,
) {
    companion object {
        const val MAX_HOME_DIM_PERCENT = StoredHomeSettings.MAX_DIM_PERCENT
        const val HOME_DIM_STEP_PERCENT = 5
    }
}

package dev.sebesta.dastlauncher.data.icons

import android.content.res.Configuration
import dev.sebesta.dastlauncher.core.designsystem.theme.ThemeMode
import dev.sebesta.dastlauncher.data.settings.AccentSource
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings

private const val APPEARANCE_HASH_SEED = 31

internal object IconThemeConfiguration {
    fun effective(host: Configuration, themeMode: ThemeMode): Configuration {
        val night = when (themeMode) {
            ThemeMode.System -> host.uiMode and Configuration.UI_MODE_NIGHT_MASK
            ThemeMode.Light -> Configuration.UI_MODE_NIGHT_NO
            ThemeMode.Dark, ThemeMode.PureBlack -> Configuration.UI_MODE_NIGHT_YES
        }
        return Configuration(host).apply {
            uiMode = uiMode and Configuration.UI_MODE_NIGHT_MASK.inv() or night
        }
    }

    fun appearanceKey(appearance: AppearanceSettings, wallpaperStamp: Int): Int {
        val accentPart = when (val accent = appearance.accent) {
            AccentSource.Wallpaper -> wallpaperStamp
            is AccentSource.Custom -> accent.argb
            is AccentSource.Preset -> accent.name.hashCode()
        }
        val iconSourcePart = APPEARANCE_HASH_SEED * appearance.themedIcons.hashCode() +
            appearance.materialSymbolsDefault.hashCode() +
            appearance.unknownAppIconFallback.hashCode() +
            appearance.iconTweaks.hashCode()
        return APPEARANCE_HASH_SEED * APPEARANCE_HASH_SEED * accentPart + iconSourcePart
    }
}

package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.data.backup.BackupTheme
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.feature.settings.R

/** The theme a file carries, as the confirmation names it. The mapping itself is [BackupTheme]'s. */
internal enum class RestoreTheme(@StringRes val label: Int) {
    System(R.string.backup_theme_system),
    Light(R.string.backup_theme_light),
    Dark(R.string.backup_theme_dark),
    PureBlack(R.string.backup_theme_pure_black),
    ;

    companion object {
        fun of(choice: String): RestoreTheme = when (choice) {
            SettingKey.THEME_LIGHT -> Light
            SettingKey.THEME_DARK -> Dark
            SettingKey.THEME_PURE_BLACK -> PureBlack
            else -> System
        }
    }
}

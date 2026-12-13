package dev.sebesta.dastlauncher.feature.settings

import androidx.annotation.StringRes

/** The title of a page, which the header shows. */
@StringRes
internal fun SettingsPage.title(): Int = when (this) {
    SettingsPage.Root -> R.string.settings_title
    SettingsPage.Appearance -> R.string.settings_section_appearance
    SettingsPage.IconPacks -> R.string.settings_icon_packs_title
    SettingsPage.Home -> R.string.settings_section_home
    SettingsPage.Search -> R.string.settings_section_search
    SettingsPage.Gestures -> R.string.settings_section_gestures
    SettingsPage.Backup -> R.string.settings_section_backup
    SettingsPage.About -> R.string.settings_section_about
}

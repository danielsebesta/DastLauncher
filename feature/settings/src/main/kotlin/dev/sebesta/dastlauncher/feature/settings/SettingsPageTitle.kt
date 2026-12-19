package dev.sebesta.dastlauncher.feature.settings

import androidx.annotation.StringRes

/** The title of a page, which the header shows. */
@StringRes
internal fun SettingsPage.title(): Int = when (this) {
    SettingsPage.Root -> R.string.settings_title
    SettingsPage.Appearance -> R.string.settings_section_appearance
    SettingsPage.Themes -> R.string.settings_themes_title
    SettingsPage.IconPacks -> R.string.settings_icon_packs_title
    SettingsPage.Home -> R.string.settings_section_home
    SettingsPage.Modes -> R.string.settings_modes_title
    SettingsPage.Search -> R.string.settings_section_search
    SettingsPage.Notifications -> R.string.settings_section_notifications
    SettingsPage.Gestures -> R.string.settings_section_gestures
    SettingsPage.Privacy -> R.string.settings_section_privacy
    SettingsPage.Backup -> R.string.settings_section_backup
    SettingsPage.About -> R.string.settings_section_about
}

/**
 * The titles that lead to a page from the root, outermost first: what a search result shows. Modes is a
 * root section like Home, so the default single-title path is its whole path.
 */
internal fun SettingsPage.path(): List<Int> = when (this) {
    SettingsPage.Themes, SettingsPage.IconPacks -> listOf(SettingsPage.Appearance.title(), title())
    else -> listOf(title())
}

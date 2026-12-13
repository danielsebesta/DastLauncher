package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsPage

/**
 * The sections of the settings root, in order.
 *
 * @param page the page the section opens, or null while its logic is not built and its row says so.
 */
internal enum class SettingsSection(@StringRes val title: Int, val page: SettingsPage?) {
    Appearance(R.string.settings_section_appearance, SettingsPage.Appearance),
    Home(R.string.settings_section_home, SettingsPage.Home),
    Search(R.string.settings_section_search, SettingsPage.Search),
    Notifications(R.string.settings_section_notifications, null),
    Gestures(R.string.settings_section_gestures, SettingsPage.Gestures),
    Privacy(R.string.settings_section_privacy, null),
    Backup(R.string.settings_section_backup, SettingsPage.Backup),
    About(R.string.settings_section_about, SettingsPage.About),
}

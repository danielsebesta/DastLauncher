package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsPage

/**
 * The sections of the settings root, in order.
 *
 * @param page the page the section opens, or null while its logic is not built and its row says so.
 */
internal enum class SettingsSection(@StringRes val title: Int, val page: SettingsPage?, val symbol: String) {
    Appearance(R.string.settings_section_appearance, SettingsPage.Appearance, "image"),
    Home(R.string.settings_section_home, SettingsPage.Home, "home"),

    // "schedule" is in the bundled symbol subset; modes are schedule/NFC/pin contexts. If the subset
    // ever drops it the badge is simply empty (codepointOf returns null) and the row still reads.
    Modes(R.string.settings_modes_title, SettingsPage.Modes, "schedule"),
    Search(R.string.settings_section_search, SettingsPage.Search, "search"),
    Notifications(R.string.settings_section_notifications, SettingsPage.Notifications, "music_note"),
    Gestures(R.string.settings_section_gestures, SettingsPage.Gestures, "settings"),
    Privacy(R.string.settings_section_privacy, SettingsPage.Privacy, "lock"),
    Backup(R.string.settings_section_backup, SettingsPage.Backup, "upload"),
    About(R.string.settings_section_about, SettingsPage.About, "menu_book"),
}

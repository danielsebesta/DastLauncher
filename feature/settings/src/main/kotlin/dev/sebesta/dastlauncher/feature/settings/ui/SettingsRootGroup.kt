package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.annotation.StringRes
import dev.sebesta.dastlauncher.feature.settings.R

internal enum class SettingsRootGroup(@param:StringRes val heading: Int, val sections: List<SettingsSection>) {
    Appearance(
        R.string.settings_group_appearance,
        listOf(SettingsSection.Theme, SettingsSection.Icons, SettingsSection.Text),
    ),
    Home(
        R.string.settings_group_home,
        listOf(
            SettingsSection.Home,
            SettingsSection.Rail,
            SettingsSection.Glance,
            SettingsSection.DastButton,
            SettingsSection.Modes,
        ),
    ),
    Notifications(R.string.settings_group_notifications, listOf(SettingsSection.Notifications)),
    Controls(R.string.settings_group_controls, listOf(SettingsSection.Gestures, SettingsSection.Search)),
    Backup(
        R.string.settings_group_backup,
        listOf(SettingsSection.Backup, SettingsSection.Guide, SettingsSection.Privacy),
    ),
    About(
        R.string.settings_section_about,
        listOf(SettingsSection.WhatsNew, SettingsSection.Restart, SettingsSection.About),
    ),
}

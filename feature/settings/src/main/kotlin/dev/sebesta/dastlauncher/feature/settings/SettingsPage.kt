package dev.sebesta.dastlauncher.feature.settings

import androidx.annotation.StringRes

enum class SettingsPage(@param:StringRes val title: Int) {
    Root(R.string.settings_title),
    Theme(R.string.settings_section_theme),
    Icons(R.string.settings_section_icons),
    Text(R.string.settings_section_text),
    Home(R.string.settings_home_group_screen),
    Rail(R.string.settings_section_rail),
    Glance(R.string.settings_section_glance),
    DastButton(R.string.settings_dast_button_group),
    Modes(R.string.settings_modes_title),
    Notifications(R.string.settings_section_notifications),
    Gestures(R.string.settings_section_gestures),
    Search(R.string.settings_section_search),
    Backup(R.string.settings_section_backup),
    Privacy(R.string.settings_section_privacy),
    About(R.string.settings_about_title),
    HiddenApps(R.string.settings_hidden_apps_title),
    IconCoverage(R.string.settings_icon_coverage_title),
}

internal val SettingsPage.parent: SettingsPage
    get() = when (this) {
        SettingsPage.HiddenApps -> SettingsPage.Home
        SettingsPage.IconCoverage -> SettingsPage.Icons
        else -> SettingsPage.Root
    }

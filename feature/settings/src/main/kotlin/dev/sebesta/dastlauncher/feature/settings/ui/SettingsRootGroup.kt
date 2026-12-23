package dev.sebesta.dastlauncher.feature.settings.ui

internal enum class SettingsRootGroup(val sections: List<SettingsSection>) {
    Appearance(
        listOf(SettingsSection.Theme, SettingsSection.Icons, SettingsSection.Text),
    ),
    Home(
        listOf(
            SettingsSection.Home,
            SettingsSection.Rail,
            SettingsSection.Glance,
            SettingsSection.DastButton,
            SettingsSection.Modes,
        ),
    ),
    Notifications(listOf(SettingsSection.Notifications)),
    Controls(listOf(SettingsSection.Gestures, SettingsSection.Search)),
    Backup(
        listOf(SettingsSection.Backup, SettingsSection.Guide, SettingsSection.Privacy),
    ),
    About(
        listOf(SettingsSection.WhatsNew, SettingsSection.Restart, SettingsSection.About),
    ),
}

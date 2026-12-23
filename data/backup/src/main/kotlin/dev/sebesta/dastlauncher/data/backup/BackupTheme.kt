package dev.sebesta.dastlauncher.data.backup

object BackupTheme {
    fun choice(settings: BackupSettings): String = when (val theme = settings.choices[SettingKey.THEME]) {
        SettingKey.THEME_LIGHT, SettingKey.THEME_DARK -> theme
        SettingKey.THEME_PURE_BLACK -> SettingKey.THEME_DARK
        else -> SettingKey.THEME_SYSTEM
    }

    fun blackBackground(settings: BackupSettings): Boolean =
        settings.flags[SettingKey.BLACK_BACKGROUND] == true ||
            settings.choices[SettingKey.THEME] == SettingKey.THEME_PURE_BLACK

    fun with(settings: BackupSettings, choice: String, blackBackground: Boolean): BackupSettings = settings.copy(
        choices = settings.choices + (SettingKey.THEME to choice),
        flags = settings.flags + (SettingKey.BLACK_BACKGROUND to blackBackground),
    )
}

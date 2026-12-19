package dev.sebesta.dastlauncher.data.backup

object BackupTheme {
    fun effectiveChoice(settings: BackupSettings): String {
        val theme = settings.choices[SettingKey.THEME]
        val blackBackground = settings.flags[SettingKey.BLACK_BACKGROUND] == true
        return when {
            theme == SettingKey.THEME_PURE_BLACK -> SettingKey.THEME_PURE_BLACK
            blackBackground && theme != SettingKey.THEME_LIGHT -> SettingKey.THEME_PURE_BLACK
            theme == SettingKey.THEME_LIGHT -> SettingKey.THEME_LIGHT
            theme == SettingKey.THEME_DARK -> SettingKey.THEME_DARK
            else -> SettingKey.THEME_SYSTEM
        }
    }

    fun withChoice(settings: BackupSettings, choice: String): BackupSettings {
        val theme = when (choice) {
            SettingKey.THEME_PURE_BLACK, SettingKey.THEME_DARK -> SettingKey.THEME_DARK
            SettingKey.THEME_LIGHT -> SettingKey.THEME_LIGHT
            else -> SettingKey.THEME_SYSTEM
        }
        val blackBackground = choice == SettingKey.THEME_PURE_BLACK
        return settings.copy(
            choices = settings.choices + (SettingKey.THEME to theme),
            flags = settings.flags + (SettingKey.BLACK_BACKGROUND to blackBackground),
        )
    }
}

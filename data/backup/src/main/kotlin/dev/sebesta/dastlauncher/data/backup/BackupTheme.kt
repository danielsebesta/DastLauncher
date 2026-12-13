package dev.sebesta.dastlauncher.data.backup

/**
 * The one mapping between the theme a caller holds and the settings a backup carries.
 *
 * The wire format predates the pure-black theme mode: it holds a theme choice (`system`, `light` or `dark`) and a
 * separate black-background flag, and a backup written by current `main` holds pure black as theme `dark` with the
 * flag on. [withChoice] keeps writing that legacy-consistent pair, so a new backup still restores as pure black on
 * `main`, and the format version does not change. [effectiveChoice] is the way back: it reads a legacy pair (theme
 * `dark` with the flag on, or the flag alone) and a `pure_black` choice alike, so every backup written so far
 * restores to the theme it was written from. The flag only ever showed in a dark theme, so `light` keeps winning
 * over it; in every other theme an unknown or missing choice falls back to `system`, flag on included.
 */
object BackupTheme {
    /** The theme [settings] effectively holds, as a [SettingKey] theme choice. */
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

    /** [settings] carrying [choice] in the legacy-consistent wire form; an unknown choice falls back to `system`. */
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

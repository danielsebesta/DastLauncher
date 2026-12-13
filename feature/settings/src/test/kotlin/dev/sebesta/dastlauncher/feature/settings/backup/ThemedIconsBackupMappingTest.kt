package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import org.junit.Assert.assertEquals
import org.junit.Test

/** The themed-icons switch in a backup: exported under the catalog key `themed_icons`, imported back from it. */
class ThemedIconsBackupMappingTest {
    @Test
    fun theLiveSwitchIsExportedUnderThemedIcons() {
        val exported = BackupSettingsMapping.fromLive(
            appearance = AppearanceSettings(themedIcons = true),
            home = HomeSettings(),
            gestures = GestureBindings.Defaults,
            iconPacks = emptyList(),
            respectDoNotDisturb = true,
            launchSingleMatch = false,
        )

        assertEquals(true, exported.flags[SettingKey.THEMED_ICONS])
        assertEquals("themed_icons", SettingKey.THEMED_ICONS)
    }

    @Test
    fun aBackupAskingForThemedIconsReadsBackAsOn() {
        val settings = BackupSettings(flags = mapOf(SettingKey.THEMED_ICONS to true))

        assertEquals(true, BackupSettingsMapping.themedIconsOf(settings))
    }

    @Test
    fun aBackupWithoutTheFlagReadsAsTheOffDefault() {
        assertEquals(false, BackupSettingsMapping.themedIconsOf(BackupSettings()))
    }
}

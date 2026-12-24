package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import org.junit.Assert.assertEquals
import org.junit.Test

class RailLookBackupTest {
    @Test
    fun `letter size and spacing survive a backup`() {
        val look = RailLook(letterSp = 21, spacingPercent = 35)
        val settings = BackupSettingsMapping.fromLive(
            appearance = AppearanceSettings(),
            home = HomeSettings(railLook = look),
            gestures = GestureBindings.Defaults,
            iconPacks = emptyList(),
            respectDoNotDisturb = true,
            launchSingleMatch = false,
        )

        assertEquals(look, BackupSettingsMapping.railLookOf(settings))
    }

    @Test
    fun `a backup without them gives the default rail`() {
        assertEquals(RailLook(), BackupSettingsMapping.railLookOf(BackupSettings()))
        val onlySize = BackupSettings(numbers = mapOf(SettingKey.RAIL_LETTER_SP to 15))
        assertEquals(RailLook(letterSp = 15), BackupSettingsMapping.railLookOf(onlySize))
    }
}

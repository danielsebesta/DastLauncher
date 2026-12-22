package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import dev.sebesta.dastlauncher.data.settings.IconTweaks
import org.junit.Assert.assertEquals
import org.junit.Test

class IconTweaksBackupMappingTest {
    @Test
    fun theIconTweaksSurviveAnExportAndAnImport() {
        val tweaks = IconTweaks(contrastPercent = 60, invert = true)
        val exported = BackupSettingsMapping.fromLive(
            appearance = AppearanceSettings(iconTweaks = tweaks),
            home = HomeSettings(),
            gestures = GestureBindings.Defaults,
            iconPacks = emptyList(),
            respectDoNotDisturb = true,
            launchSingleMatch = false,
        )

        assertEquals(tweaks, BackupSettingsMapping.iconTweaksOf(exported))
    }

    @Test
    fun aBackupWithoutIconTweaksReadsAsNeutral() {
        assertEquals(IconTweaks(), BackupSettingsMapping.iconTweaksOf(BackupSettings()))
    }

    @Test
    fun theThemedSwitchesOfAnOlderBackupChangeNothing() {
        val older = BackupSettings(flags = mapOf("themed_icons" to false, "icon_derive_glyph" to false))

        assertEquals(IconTweaks(), BackupSettingsMapping.iconTweaksOf(older))
    }
}

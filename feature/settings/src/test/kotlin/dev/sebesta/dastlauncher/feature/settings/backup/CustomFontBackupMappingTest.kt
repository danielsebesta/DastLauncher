package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.core.designsystem.theme.LauncherFont
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.CustomFont
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The font choice in a backup (parity C8): the file itself never travels, so the export only marks "custom" and
 * an import can only keep a reference this install already has — everything else reads as the default.
 */
class CustomFontBackupMappingTest {
    @Test
    fun aPickedFontExportsTheCustomMarker() {
        val exported = BackupSettingsMapping.fromLive(
            appearance = AppearanceSettings(customFont = CustomFont("font-1", "Inter")),
            home = HomeSettings(),
            gestures = GestureBindings.Defaults,
            iconPacks = emptyList(),
            respectDoNotDisturb = true,
            launchSingleMatch = false,
        )

        assertEquals("custom", exported.texts[SettingKey.FONT])
        assertTrue(BackupSettingsMapping.fontIsCustom(exported))
        assertEquals(LauncherFont.Allo, BackupSettingsMapping.fontOf(exported))
    }

    @Test
    fun theBundledAndSystemChoicesKeepTheirMarkers() {
        val bundled = backupWith(AppearanceSettings())
        val system = backupWith(AppearanceSettings(font = LauncherFont.System))

        assertEquals("bundled", bundled.texts[SettingKey.FONT])
        assertEquals("system", system.texts[SettingKey.FONT])
        assertFalse(BackupSettingsMapping.fontIsCustom(bundled))
        assertFalse(BackupSettingsMapping.fontIsCustom(system))
    }

    @Test
    fun onlyTheCustomMarkerReadsAsACustomChoice() {
        assertTrue(BackupSettingsMapping.fontIsCustom(BackupSettings(texts = mapOf(SettingKey.FONT to "custom"))))
        assertFalse(BackupSettingsMapping.fontIsCustom(BackupSettings(texts = mapOf(SettingKey.FONT to "system"))))
        assertFalse(BackupSettingsMapping.fontIsCustom(BackupSettings(texts = mapOf(SettingKey.FONT to "bundled"))))
        assertFalse(BackupSettingsMapping.fontIsCustom(BackupSettings()))
    }

    @Test
    fun aCustomMarkerReadsAsTheBundledDefaultApartFromTheFile() {
        val settings = BackupSettings(texts = mapOf(SettingKey.FONT to "custom"))

        assertEquals(LauncherFont.Allo, BackupSettingsMapping.fontOf(settings))
    }

    private fun backupWith(appearance: AppearanceSettings): BackupSettings = BackupSettingsMapping.fromLive(
        appearance = appearance,
        home = HomeSettings(),
        gestures = GestureBindings.Defaults,
        iconPacks = emptyList(),
        respectDoNotDisturb = true,
        launchSingleMatch = false,
    )
}

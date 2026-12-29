package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.core.designsystem.theme.ListDensity
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import org.junit.Assert.assertEquals
import org.junit.Test

class FontSizeBackupMappingTest {
    @Test
    fun theLiveSizeIsExportedUnderFontSize() {
        val exported = BackupSettingsMapping.fromLive(
            appearance = AppearanceSettings(fontSize = FontSize.Large),
            home = HomeSettings(),
            gestures = GestureBindings.Defaults,
            iconPacks = emptyList(),
            respectDoNotDisturb = true,
            launchSingleMatch = false,
        )

        assertEquals("large", exported.choices[SettingKey.FONT_SIZE])
        assertEquals("font_size", SettingKey.FONT_SIZE)
    }

    @Test
    fun densityRoundTripsAndOldBackupsUseDefaultRows() {
        ListDensity.entries.forEach { density ->
            val exported = BackupSettingsMapping.fromLive(
                appearance = AppearanceSettings(listDensity = density),
                home = HomeSettings(),
                gestures = GestureBindings.Defaults,
                iconPacks = emptyList(),
                respectDoNotDisturb = true,
                launchSingleMatch = false,
            )
            assertEquals(density, BackupSettingsMapping.listDensityOf(exported))
        }
        assertEquals(ListDensity.Normal, BackupSettingsMapping.listDensityOf(BackupSettings()))
    }

    @Test
    fun everyStepRoundTrips() {
        FontSize.entries.forEach { size ->
            val settings = BackupSettings(choices = mapOf(SettingKey.FONT_SIZE to size.key))

            assertEquals(size, BackupSettingsMapping.fontSizeOf(settings))
        }
    }

    @Test
    fun aBackupWithoutTheChoiceReadsAsTheDefault() {
        assertEquals(FontSize.Default, BackupSettingsMapping.fontSizeOf(BackupSettings()))
    }

    @Test
    fun aSizeThisVersionDoesNotKnowReadsAsTheDefault() {
        val settings = BackupSettings(choices = mapOf(SettingKey.FONT_SIZE to "huge"))

        assertEquals(FontSize.Default, BackupSettingsMapping.fontSizeOf(settings))
    }
}

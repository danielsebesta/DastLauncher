package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.BackupSettings
import dev.sebesta.dastlauncher.data.backup.SettingKey
import dev.sebesta.dastlauncher.data.settings.DastButtonSettings
import org.junit.Assert.assertEquals
import org.junit.Test

class DastButtonLogoBackupMappingTest {
    @Test
    fun theChoiceIsExportedAsAFlag() {
        val flags = mutableMapOf<String, Boolean>()

        DastButtonBackupMapping.entries(DastButtonSettings(useLogo = true), flags, mutableMapOf(), mutableMapOf())

        assertEquals(true, flags[SettingKey.DAST_BUTTON_USE_LOGO])
    }

    @Test
    fun theChoiceComesBackFromTheFlag() {
        val settings = BackupSettings(flags = mapOf(SettingKey.DAST_BUTTON_USE_LOGO to true))

        assertEquals(true, DastButtonBackupMapping.fromBackup(settings).useLogo)
    }

    @Test
    fun aBackupWrittenBeforeTheChoiceExistedKeepsTheIconOfTheAction() {
        assertEquals(false, DastButtonBackupMapping.fromBackup(BackupSettings()).useLogo)
    }
}

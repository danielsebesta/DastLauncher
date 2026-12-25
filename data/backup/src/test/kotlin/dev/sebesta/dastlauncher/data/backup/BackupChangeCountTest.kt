package dev.sebesta.dastlauncher.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BackupChangeCountTest {
    private val mail = AppReference("com.example.mail", "Main", ProfileKind.PERSONAL)

    private fun changes(current: BackupSettings, inFile: BackupSettings): Int? {
        val request = ImportRequest(
            ready = BackupReady(document(settings = inFile), emptySet()),
            device = DeviceSnapshot(true, installed(mail), emptySet(), workProfilePresent = false),
            currentSettings = current,
            currentWebSearch = document().webSearch,
            currentLayout = BackupLayout(),
            currentUsage = emptyList(),
            selectedSections = BackupSection.entries.toSet(),
        )
        return requirePlan(BackupCodec.planImport(request)).extras.changedCounts[BackupSection.SETTINGS]
    }

    @Test
    fun aSettingTheFileDoesNotContainIsNotCountedAsAChange() {
        val current = BackupSettings(flags = mapOf(SettingKey.RAIL_SHOWN to false))

        assertNull(changes(current, inFile = BackupSettings()))
    }

    @Test
    fun aSettingTheFileContainsIsCountedWhenItDiffers() {
        val current = BackupSettings(flags = mapOf(SettingKey.RAIL_SHOWN to false))

        assertEquals(1, changes(current, inFile = BackupSettings(flags = mapOf(SettingKey.RAIL_SHOWN to true))))
    }
}

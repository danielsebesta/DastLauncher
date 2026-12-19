package dev.sebesta.dastlauncher.data.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Modes registration: one section after Home, and every modes id inside it. */
class ModesSettingRegistrationTest {
    @Test
    fun `Modes is the section after Home`() {
        val sections = SettingSection.entries
        assertEquals(11, sections.size)
        assertEquals(
            sections.indexOf(SettingSection.Home) + 1,
            sections.indexOf(SettingSection.Modes),
        )
        assertTrue(sections.indexOf(SettingSection.Modes) < sections.indexOf(SettingSection.BackupAndReset))
    }

    @Test
    fun `every modes setting id belongs to the Modes section`() {
        val modesIds = listOf(
            SettingId.Modes,
            SettingId.ModeAutomatic,
            SettingId.ModeFavourites,
            SettingId.ModeHiddenApps,
            SettingId.ModeWallpaper,
            SettingId.ModeSchedule,
            SettingId.ModeNfcTag,
        )
        assertTrue(modesIds.all { it.section == SettingSection.Modes })
        assertEquals(modesIds.size, SettingId.entries.count { it.section == SettingSection.Modes })
    }
}

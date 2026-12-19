package dev.sebesta.dastlauncher.feature.settings

import dev.sebesta.dastlauncher.feature.settings.modes.ModesRootSummary
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsSection
import dev.sebesta.dastlauncher.feature.settings.ui.summaryName
import dev.sebesta.dastlauncher.feature.settings.ui.summaryRes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Modes sits after Home everywhere the root order is spoken: page, section, title, path, summary. */
class SettingsModesInsertionTest {
    @Test
    fun `Modes page follows Home and saved state resolves it by name`() {
        val pages = SettingsPage.entries
        assertEquals(pages.indexOf(SettingsPage.Home) + 1, pages.indexOf(SettingsPage.Modes))
        assertEquals(SettingsPage.Modes, pages.firstOrNull { it.name == "Modes" })
    }

    @Test
    fun `Modes title is the modes title and its path is that title alone`() {
        assertEquals(R.string.settings_modes_title, SettingsPage.Modes.title())
        assertEquals(listOf(R.string.settings_modes_title), SettingsPage.Modes.path())
    }

    @Test
    fun `every page title is distinct so search paths cannot name the wrong page`() {
        val titles = SettingsPage.entries.map { it.title() }
        assertEquals(titles.size, titles.toSet().size)
    }

    @Test
    fun `Modes section follows Home, opens the Modes page and carries a symbol`() {
        val sections = SettingsSection.entries
        val modes = sections[sections.indexOf(SettingsSection.Home) + 1]
        assertEquals(SettingsSection.Modes, modes)
        assertEquals(SettingsPage.Modes, modes.page)
        assertEquals(R.string.settings_modes_title, modes.title)
        assertTrue(modes.symbol.isNotBlank())
    }

    @Test
    fun `root summary words match pinned, active and automatic`() {
        assertEquals(R.string.settings_modes_summary_none, ModesRootSummary.Automatic.summaryRes())
        assertNull(ModesRootSummary.Automatic.summaryName())
        assertEquals(R.string.settings_modes_summary_pinned, ModesRootSummary.Pinned("Work").summaryRes())
        assertEquals("Work", ModesRootSummary.Pinned("Work").summaryName())
        assertEquals(R.string.settings_modes_summary_active, ModesRootSummary.Active("Work").summaryRes())
        assertEquals("Work", ModesRootSummary.Active("Work").summaryName())
    }
}

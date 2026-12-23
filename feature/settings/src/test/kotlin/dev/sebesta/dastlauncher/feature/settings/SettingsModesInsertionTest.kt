package dev.sebesta.dastlauncher.feature.settings

import dev.sebesta.dastlauncher.feature.settings.modes.ModesRootSummary
import dev.sebesta.dastlauncher.feature.settings.search.directEvent
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsRootGroup
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsSection
import dev.sebesta.dastlauncher.feature.settings.ui.summaryName
import dev.sebesta.dastlauncher.feature.settings.ui.summaryRes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SettingsModesInsertionTest {
    @Test
    fun `saved state resolves the Modes page by its name`() {
        val pages = SettingsPage.entries
        assertEquals(SettingsPage.Modes, pages.firstOrNull { it.name == "Modes" })
    }

    @Test
    fun `Modes page is titled Modes`() {
        assertEquals(R.string.settings_modes_title, SettingsPage.Modes.title)
    }

    @Test
    fun `every page title is distinct so search paths cannot name the wrong page`() {
        val titles = SettingsPage.entries.map { it.title }
        assertEquals(titles.size, titles.toSet().size)
    }

    @Test
    fun `Modes closes the Home group and opens the Modes page`() {
        val modes = SettingsRootGroup.Home.sections.last()
        assertEquals(SettingsSection.Modes, modes)
        assertEquals(SettingsPage.Modes, modes.page)
        assertEquals(R.string.settings_modes_title, modes.title)
    }

    @Test
    fun `every section belongs to exactly one group and every page is reached from the root once`() {
        val listed = SettingsRootGroup.entries.flatMap { it.sections }
        assertEquals(SettingsSection.entries.toSet(), listed.toSet())
        assertEquals(listed.size, listed.toSet().size)
        assertEquals(SettingsPage.entries - SettingsPage.Root, listed.mapNotNull { it.page }.sorted())
    }

    @Test
    fun `sections without a page run their action straight away`() {
        val direct = SettingsSection.entries.filter { it.page == null }.mapNotNull { it.action?.directEvent() }
        assertEquals(
            listOf(
                SettingsEvent.GuideRequested,
                SettingsEvent.WhatsNewRequested,
                SettingsEvent.RestartRequested,
            ),
            direct,
        )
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

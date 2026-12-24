package dev.sebesta.dastlauncher.feature.widgets

import dev.sebesta.dastlauncher.core.ui.rail.RailEntry
import dev.sebesta.dastlauncher.core.ui.rail.RailEntryKind
import dev.sebesta.dastlauncher.feature.widgets.picker.PickerRailSections
import dev.sebesta.dastlauncher.feature.widgets.picker.SUGGESTIONS_RAIL_LETTER
import org.junit.Assert.assertEquals
import org.junit.Test

class PickerRailSectionsTest {
    private val home = listOf(RailEntry("favourites", "", RailEntryKind.Favourites)) +
        listOf("A", "B", "C", "D", "E").map { RailEntry(it, it, RailEntryKind.Section) } +
        RailEntry("settings", "", RailEntryKind.Settings)
    private val sections = PickerRailSections(home, listOf(SUGGESTIONS_RAIL_LETTER, "B", "D"))

    @Test
    fun `the letters of Home keep their order and those without widgets are muted`() {
        assertEquals(listOf("", "A", "B", "C", "D", "E"), sections.entries.map { it.label })
        assertEquals(listOf("A", "C", "E"), sections.entries.filter { it.muted }.map { it.label })
    }

    @Test
    fun `a letter without widgets opens the next one that has some, or the last`() {
        assertEquals(listOf(0, 1, 1, 2, 2, 2), (0..5).map(sections::sectionOf))
        assertEquals(listOf(0, 2, 4), (0..2).map(sections::entryOf))
    }

    @Test
    fun `a step up from a letter skips the muted one before it`() {
        assertEquals(1, sections.sectionToward(entry = 3, from = 4))
        assertEquals(2, sections.sectionToward(entry = 3, from = 2))
        assertEquals(0, sections.sectionToward(entry = 1, from = 2))
    }

    @Test
    fun `a widget whose letter Home does not have belongs to the letter before it`() {
        val sections = PickerRailSections(home, listOf("B", "Q", "D"))

        assertEquals(listOf(2, 2, 4), (0..2).map(sections::entryOf))
        assertEquals(0, sections.sectionOf(0))
    }
}

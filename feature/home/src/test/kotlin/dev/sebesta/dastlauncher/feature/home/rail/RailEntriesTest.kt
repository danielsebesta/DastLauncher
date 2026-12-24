package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.ui.rail.RailEntry
import dev.sebesta.dastlauncher.core.ui.rail.RailEntryKind
import dev.sebesta.dastlauncher.core.ui.rail.TickStrength
import dev.sebesta.dastlauncher.feature.home.data.toHomeSection
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RailEntriesTest {
    private fun section(label: String) = AppSection(label = label, entries = emptyList()).toHomeSection()

    @Test
    fun theRailHasTheStarFirstThenOnlyTheSectionsThatExistThenSettings() {
        val entries = railEntries(listOf(section("A"), section("C"), section("Ch")))

        assertEquals(listOf("", "A", "C", "Ch", ""), entries.map { it.label })
        assertEquals(RailEntryKind.Favourites, entries.first().kind)
        assertEquals(List(3) { RailEntryKind.Section }, entries.drop(1).dropLast(1).map { it.kind })
        assertEquals(RailEntryKind.Settings, entries.last().kind)
        assertEquals(SETTINGS_RAIL_KEY, entries.last().key)
    }

    @Test
    fun theHashSectionIsTheCircleThenSettingsIsLast() {
        val entries = railEntries(listOf(section("A"), section(AppSection.OTHER)))

        assertEquals(
            listOf(RailEntryKind.Favourites, RailEntryKind.Section, RailEntryKind.Symbols, RailEntryKind.Settings),
            entries.map { it.kind },
        )
        assertEquals(RailEntryKind.Settings, entries.last().kind)
    }

    @Test
    fun withoutAHashSectionThereIsNoCircleButSettingsRemains() {
        val entries = railEntries(listOf(section("A"), section("B")))

        assertEquals(emptyList<RailEntry>(), entries.filter { it.kind == RailEntryKind.Symbols })
        assertEquals(RailEntryKind.Settings, entries.last().kind)
    }

    @Test
    fun withNoAppsTheStarAndSettingsRemain() {
        assertEquals(
            listOf(RailEntryKind.Favourites, RailEntryKind.Settings),
            railEntries(emptyList()).map { it.kind },
        )
    }

    @Test
    fun theStarHashAndSettingsTickHarderThanLetters() {
        val entries = railEntries(listOf(section("A"), section(AppSection.OTHER)))

        assertEquals(
            listOf(TickStrength.Boundary, TickStrength.Letter, TickStrength.Boundary, TickStrength.Boundary),
            entries.map { it.tickStrength },
        )
    }

    @Test
    fun settingsIsSyntheticAndNeverUsesAnAppSectionLabel() {
        val entries = railEntries(listOf(section("A"), section("Settings"), section(AppSection.OTHER)))

        assertTrue(entries.any { it.kind == RailEntryKind.Section && it.label == "Settings" })
        assertEquals(1, entries.count { it.kind == RailEntryKind.Settings })
        assertFalse(entries.last().label == "Settings")
        assertEquals(SETTINGS_RAIL_KEY, entries.last().key)
    }
}

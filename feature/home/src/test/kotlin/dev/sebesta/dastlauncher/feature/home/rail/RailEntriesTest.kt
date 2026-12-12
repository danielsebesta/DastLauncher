package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.core.model.AppSection
import org.junit.Assert.assertEquals
import org.junit.Test

class RailEntriesTest {
    private fun section(label: String) = AppSection(label = label, entries = emptyList())

    @Test
    fun theRailHasTheStarFirstThenOnlyTheSectionsThatExist() {
        val entries = railEntries(listOf(section("A"), section("C"), section("Ch")))

        assertEquals(listOf("", "A", "C", "Ch"), entries.map { it.label })
        assertEquals(RailEntryKind.Favourites, entries.first().kind)
        assertEquals(List(3) { RailEntryKind.Section }, entries.drop(1).map { it.kind })
    }

    @Test
    fun theHashSectionIsTheCircleAtTheBottom() {
        val entries = railEntries(listOf(section("A"), section(AppSection.OTHER)))

        assertEquals(RailEntryKind.Symbols, entries.last().kind)
    }

    @Test
    fun withoutAHashSectionThereIsNoCircle() {
        val entries = railEntries(listOf(section("A"), section("B")))

        assertEquals(emptyList<RailEntry>(), entries.filter { it.kind == RailEntryKind.Symbols })
    }

    @Test
    fun withNoAppsOnlyTheStarRemains() {
        assertEquals(listOf(RailEntryKind.Favourites), railEntries(emptyList()).map { it.kind })
    }

    @Test
    fun theStarAndTheCircleTickHarderThanLetters() {
        val entries = railEntries(listOf(section("A"), section(AppSection.OTHER)))

        assertEquals(
            listOf(TickStrength.Boundary, TickStrength.Letter, TickStrength.Boundary),
            entries.map { it.tickStrength },
        )
    }
}

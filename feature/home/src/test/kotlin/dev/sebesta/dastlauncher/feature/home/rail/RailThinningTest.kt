package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.core.model.AppSection
import org.junit.Assert.assertEquals
import org.junit.Test

class RailThinningTest {
    private val entries = railEntries(
        listOf("C", "D", "F", "G", "M", "P", "S", "T", "V", "Y").map { AppSection(it, emptyList()) },
    )

    private fun drawn(pitch: Float) = entries.indices
        .filterNot { RailThinning.isThinned(entries, it, pitch, thinPitch = THIN_PITCH) }
        .joinToString(" ") { entries[it].label.ifEmpty { entries[it].kind.name } }

    @Test
    fun slotsTallEnoughDrawEveryGlyph() {
        assertEquals("Favourites C D F G M P S T V Y Settings", drawn(pitch = THIN_PITCH))
    }

    @Test
    fun shortSlotsThinEverySecondLetterAndTheLetterBesideTheGear() {
        // The landscape rail drew the Y beside the gear, and the two overlapped.
        assertEquals("Favourites D G P T Settings", drawn(pitch = THIN_PITCH - 1f))
    }

    @Test
    fun aLetterBesideTheSymbolsGlyphGivesWayToo() {
        val withSymbols = railEntries(listOf("A", "B", AppSection.OTHER).map { AppSection(it, emptyList()) })

        val thinned = withSymbols.indices.filter { RailThinning.isThinned(withSymbols, it, 10f, THIN_PITCH) }

        assertEquals(listOf(1, 2), thinned)
    }

    private companion object {
        const val THIN_PITCH = 18f
    }
}

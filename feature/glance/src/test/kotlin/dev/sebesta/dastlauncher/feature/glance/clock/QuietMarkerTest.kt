package dev.sebesta.dastlauncher.feature.glance.clock

import androidx.compose.ui.unit.em
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuietMarkerTest {
    @Test
    fun aTrailingMarkerIsDrawnSmallAndTheTimeAtFullSize() {
        val text = quietMarker("7:08 PM")

        assertEquals("7:08 PM", text.text)
        val small = text.spanStyles.filter { it.item.fontSize == 0.5.em }
        assertEquals(listOf(" PM"), small.map { text.text.substring(it.start, it.end) }.filter { it.isNotEmpty() })
    }

    @Test
    fun aLeadingMarkerIsDrawnSmallToo() {
        val text = quietMarker("오후 8:50")

        val small = text.spanStyles.map { text.text.substring(it.start, it.end) }.filter { it.isNotEmpty() }
        assertEquals(listOf("오후 "), small)
    }

    @Test
    fun aTwentyFourHourClockHasNothingToQuieten() {
        val text = quietMarker("14:30")

        assertTrue(text.spanStyles.none { it.end > it.start })
        assertEquals("14:30", text.text)
    }
}

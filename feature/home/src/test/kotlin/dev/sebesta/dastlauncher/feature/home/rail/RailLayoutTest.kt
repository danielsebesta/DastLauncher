package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.core.model.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RailLayoutTest {
    private fun layout(
        count: Int,
        railTop: Float = 300f,
        columnBottom: Float = 624f,
        side: ThumbSide = ThumbSide.Right,
    ) = RailLayout.compute(
        windowWidth = 360f,
        railTop = railTop,
        columnBottom = columnBottom,
        entryCount = count,
        stripWidth = 48f,
        minPitch = 14f,
        maxPitch = 40f,
        thumbSide = side,
    )

    @Test
    fun theSlotHeightStaysBetweenTheMinimumAndTheMaximumForAnyEntryCount() {
        (5..40).forEach { count ->
            assertTrue(layout(count).geometry.pitch in 14f..40f)
        }
    }

    @Test
    fun aFewEntriesGetTheMaximumAndSitAtTheBottomOfTheRailSpan() {
        val layout = layout(5)

        assertEquals(40f, layout.geometry.pitch, 0f)
        assertEquals(424f, layout.geometry.top, 0f)
        assertEquals(624f, layout.geometry.bottom, 0.001f)
    }

    @Test
    fun theRailSpansFromTheTopOfTheFavouritesToTheBottomMarginInEvenSlots() {
        val layout = layout(12)

        assertEquals(27f, layout.geometry.pitch, 0f)
        assertEquals(300f, layout.geometry.top, 0.001f)
        assertEquals(624f, layout.geometry.bottom, 0.001f)
    }

    @Test
    fun theCzechAlphabetOnASmallWindowGetsTheMinimumAndGrowsUpwardFromTheBottom() {
        val layout = layout(33)

        assertEquals(14f, layout.geometry.pitch, 0f)
        assertEquals(624f, layout.geometry.bottom, 0.001f)
        assertTrue(layout.geometry.top < 300f)
    }

    @Test
    fun theRailNeverExtendsBelowTheBottomLimitAboveTheActionButton() {
        // columnBottom is already above the action button zone (HomeMetrics); even the full Czech
        // alphabet at minimum pitch ends exactly there, never into the button.
        val layout = layout(40)

        assertEquals(624f, layout.geometry.bottom, 0.001f)
        assertEquals(layout.geometry.bottom + layout.geometry.pitch / 2, layout.strip.bottom, 0.001f)
    }

    @Test
    fun theStripIsFlushWithTheThumbEdgeAndMirrors() {
        assertEquals(312f, layout(10).strip.left, 0f)
        assertEquals(360f, layout(10).strip.right, 0f)
        assertEquals(0f, layout(10, side = ThumbSide.Left).strip.left, 0f)
        assertEquals(48f, layout(10, side = ThumbSide.Left).strip.right, 0f)
    }

    @Test
    fun theStripExtendsHalfASlotBeyondTheColumn() {
        val layout = layout(10)

        assertEquals(layout.geometry.top - layout.geometry.pitch / 2, layout.strip.top, 0.001f)
        assertEquals(layout.geometry.bottom + layout.geometry.pitch / 2, layout.strip.bottom, 0.001f)
    }

    @Test
    fun distancesAreMeasuredFromTheThumbEdge() {
        val right = layout(10)
        val left = layout(10, side = ThumbSide.Left)

        assertEquals(10f, right.edgeDistance(350f), 0f)
        assertEquals(10f, left.edgeDistance(10f), 0f)
        assertEquals(0f, right.inwardBeyondStrip(320f), 0f)
        assertEquals(30f, right.inwardBeyondStrip(282f), 0f)
    }
}

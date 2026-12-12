package dev.sebesta.dastlauncher.feature.home.rail

import dev.sebesta.dastlauncher.feature.home.data.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RailLayoutTest {
    private fun layout(count: Int, usableHeight: Float = 640f, side: ThumbSide = ThumbSide.Right) = RailLayout.compute(
        windowWidth = 360f,
        usableHeight = usableHeight,
        columnBottom = usableHeight - 16f,
        entryCount = count,
        stripWidth = 48f,
        minPitch = 14f,
        maxPitch = 26f,
        thumbSide = side,
    )

    @Test
    fun theSlotHeightStaysBetweenTheMinimumAndTheMaximumForAnyEntryCount() {
        (5..40).forEach { count ->
            assertTrue(layout(count).geometry.pitch in 14f..26f)
        }
    }

    @Test
    fun aFewEntriesGetTheMaximumAndTheCzechAlphabetOnASmallScreenTheMinimum() {
        assertEquals(26f, layout(12).geometry.pitch, 0f)
        assertEquals(14f, layout(33).geometry.pitch, 0f)
    }

    @Test
    fun theColumnEndsAtTheBottomMarginAndStaysBelowTheTopOfTheUsableArea() {
        val layout = layout(33)

        assertEquals(624f, layout.geometry.bottom, 0.001f)
        assertTrue(layout.geometry.top > 0f)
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

        assertEquals(layout.geometry.top - 13f, layout.strip.top, 0.001f)
        assertEquals(layout.geometry.bottom + 13f, layout.strip.bottom, 0.001f)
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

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
        leftInset: Float = 0f,
        rightInset: Float = 0f,
    ) = RailLayout.compute(
        windowWidth = 360f,
        railTop = railTop,
        columnBottom = columnBottom,
        entryCount = count,
        stripWidth = 48f,
        minPitch = 14f,
        maxPitch = 40f,
        thumbSide = side,
        leftInset = leftInset,
        rightInset = rightInset,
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

    @Test
    fun theStripIsFlushWithTheSafeThumbEdgeOnBothSides() {
        // Landscape with a three-button navigation bar: the strip starts at the bar's inner edge, not the window's.
        val right = layout(10, rightInset = 48f)
        val left = layout(10, side = ThumbSide.Left, leftInset = 48f)

        assertEquals(264f, right.strip.left, 0f)
        assertEquals(312f, right.strip.right, 0f)
        assertEquals(48f, left.strip.left, 0f)
        assertEquals(96f, left.strip.right, 0f)
    }

    @Test
    fun anInsetOnTheOtherSideLeavesTheStripOnItsOwnEdge() {
        assertEquals(312f, layout(10, leftInset = 48f).strip.left, 0f)
        assertEquals(360f, layout(10, leftInset = 48f).strip.right, 0f)
        assertEquals(0f, layout(10, side = ThumbSide.Left, rightInset = 48f).strip.left, 0f)
        assertEquals(48f, layout(10, side = ThumbSide.Left, rightInset = 48f).strip.right, 0f)
    }

    @Test
    fun distancesAreMeasuredFromTheSafeThumbEdge() {
        val right = layout(10, rightInset = 48f)
        val left = layout(10, side = ThumbSide.Left, leftInset = 48f)

        // 312 is the right safe edge and 48 the left one, so the finger's distance is unchanged by the system bar.
        assertEquals(10f, right.edgeDistance(302f), 0f)
        assertEquals(10f, left.edgeDistance(58f), 0f)
        assertEquals(0f, right.inwardBeyondStrip(264f), 0f)
        assertEquals(10f, right.inwardBeyondStrip(254f), 0f)
        assertEquals(0f, left.inwardBeyondStrip(96f), 0f)
        assertEquals(10f, left.inwardBeyondStrip(106f), 0f)
    }

    @Test
    fun theSafeEdgesLeaveOutTheSystemBars() {
        val left = layout(10, side = ThumbSide.Left, leftInset = 48f, rightInset = 24f)

        assertEquals(48f, left.safeLeft, 0f)
        assertEquals(336f, left.safeRight, 0f)
        assertEquals(288f, left.safeWidth, 0f)
    }

    @Test
    fun anInsetWiderThanTheStripStillKeepsTheStripInsideTheWindow() {
        val layout = layout(10, rightInset = 350f)

        assertEquals(0f, layout.strip.left, 0f)
        assertEquals(48f, layout.strip.right, 0f)
    }
}

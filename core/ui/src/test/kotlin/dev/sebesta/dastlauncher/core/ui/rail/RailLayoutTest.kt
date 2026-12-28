package dev.sebesta.dastlauncher.core.ui.rail

import dev.sebesta.dastlauncher.core.model.RailLook
import dev.sebesta.dastlauncher.core.model.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RailLayoutTest {
    private fun layout(
        count: Int,
        top: Float = 300f,
        spacingPercent: Int = 100,
        side: ThumbSide = ThumbSide.Right,
        leftInset: Float = 0f,
        rightInset: Float = 0f,
    ) = RailLayout.compute(
        windowWidth = 360f,
        top = top,
        bottom = 624f,
        entryCount = count,
        stripWidth = 48f,
        closestPitch = 14f,
        widestPitch = 40f,
        thumbSide = side,
        leftInset = leftInset,
        rightInset = rightInset,
        look = RailLook(spacingPercent = spacingPercent),
    )

    @Test
    fun theOtherSideMirrorsTheStripAndKeepsTheLetters() {
        val right = layout(27, leftInset = 8f, rightInset = 12f)
        val left = right.mirrored()

        assertEquals(layout(27, side = ThumbSide.Left, leftInset = 8f, rightInset = 12f).strip, left.strip)
        assertEquals(right.geometry, left.geometry)
        assertEquals(right, left.mirrored())
    }

    @Test
    fun theOtherSideIsReachedOnlyNearItsEdge() {
        val rail = layout(27)

        assertTrue(rail.reachesFromOtherSide(23f, 500f, 24f))
        assertTrue(!rail.reachesFromOtherSide(24f, 500f, 24f))
        assertTrue(!rail.reachesFromOtherSide(23f, 100f, 24f))
        assertTrue(!rail.reachesFromOtherSide(350f, 500f, 24f))
    }

    @Test
    fun fullSpacingFillsTheHeightForAnyEntryCount() {
        (9..60).forEach { count ->
            assertEquals(300f, layout(count).geometry.top, 0.01f)
            assertEquals(624f, layout(count).geometry.bottom, 0.01f)
        }
    }

    @Test
    fun moreSpacingOnlyMovesTheUpperEnd() {
        val rails = (0..100 step 5).map { layout(16, spacingPercent = it).geometry }

        rails.forEach { assertEquals(624f, it.bottom, 0.01f) }
        rails.zipWithNext { before, after -> assertTrue(after.top < before.top && after.pitch > before.pitch) }
        assertEquals(14f, rails.first().pitch, 0.001f)
        assertEquals(300f, rails.last().top, 0.01f)
    }

    @Test
    fun noSpacingLeavesTheRoomThatThereIs() {
        (0..100 step 25).forEach { spacing ->
            val rail = layout(60, spacingPercent = spacing).geometry

            assertEquals(300f, rail.top, 0.01f)
            assertEquals(624f, rail.bottom, 0.01f)
        }
    }

    @Test
    fun inASheetEveryLetterKeepsItsPlaceInTheWindow() {
        val home = layout(20, rightInset = 48f)
        val sheet = home.inside(width = 312f, top = 72f)

        (0 until 20).forEach { index ->
            assertEquals(home.geometry.centerY(index), sheet.geometry.centerY(index) + 72f, 0.001f)
        }
        assertEquals(home.strip.top, sheet.strip.top + 72f, 0.001f)
        assertEquals(312f, sheet.strip.right, 0.001f)
        assertEquals(312f, sheet.safeRight, 0f)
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
    fun theRailNeverExtendsBelowTheBottomLimitAboveTheActionButton() {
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

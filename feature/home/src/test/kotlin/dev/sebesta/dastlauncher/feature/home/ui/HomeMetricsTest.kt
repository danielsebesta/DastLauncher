package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.ui.unit.Density
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The rail's place in a landscape window, where the system puts a navigation bar or a display cutout on a side edge:
 * whatever the thumb side, neither the glyphs nor the finger's distances may reach into it.
 */
class HomeMetricsTest {
    private val metrics = { thumbSide: ThumbSide, leftInset: Float, rightInset: Float ->
        homeMetrics(
            window = HomeWindow(
                width = WIDTH,
                height = HEIGHT,
                leftInset = leftInset,
                rightInset = rightInset,
                topInset = 0f,
                bottomInset = 0f,
            ),
            entryCount = ENTRIES,
            stripWidth = STRIP_WIDTH,
            preferences = HomePreferences(thumbSide = thumbSide),
            headerHeight = 0,
            requestedOffset = 0f,
            density = Density(DENSITY),
        )
    }

    @Test
    fun theRailSitsInsideTheSystemBarOnTheRightThumbSide() {
        val right = metrics(ThumbSide.Right, 0f, BAR)

        assertEquals(WIDTH - BAR - STRIP_WIDTH, right.layout.strip.left, 0f)
        assertEquals(WIDTH - BAR, right.layout.strip.right, 0f)
        assertEquals(BAR, right.rightInset, 0f)
    }

    @Test
    fun theRailSitsInsideTheSystemBarOnTheLeftThumbSide() {
        val left = metrics(ThumbSide.Left, BAR, 0f)

        assertEquals(BAR, left.layout.strip.left, 0f)
        assertEquals(BAR + STRIP_WIDTH, left.layout.strip.right, 0f)
        assertEquals(BAR, left.leftInset, 0f)
    }

    @Test
    fun aBarOnTheOtherSideDoesNotMoveTheRail() {
        val right = metrics(ThumbSide.Right, BAR, 0f)
        val left = metrics(ThumbSide.Left, 0f, BAR)

        assertEquals(WIDTH - STRIP_WIDTH, right.layout.strip.left, 0f)
        assertEquals(WIDTH, right.layout.strip.right, 0f)
        assertEquals(0f, left.layout.strip.left, 0f)
        assertEquals(STRIP_WIDTH, left.layout.strip.right, 0f)
    }

    @Test
    fun theFingersDistanceIsMeasuredFromTheSafeEdgeOnBothSides() {
        val right = metrics(ThumbSide.Right, 0f, BAR).layout
        val left = metrics(ThumbSide.Left, BAR, 0f).layout

        assertEquals(EDGE_DISTANCE, right.edgeDistance(right.safeRight - EDGE_DISTANCE), 0f)
        assertEquals(EDGE_DISTANCE, left.edgeDistance(left.safeLeft + EDGE_DISTANCE), 0f)
        assertEquals(WIDTH - BAR, right.safeRight, 0f)
        assertEquals(BAR, left.safeLeft, 0f)
    }

    @Test
    fun withoutSideInsetsTheRailIsFlushWithTheWindowOnBothSides() {
        assertEquals(WIDTH - STRIP_WIDTH, metrics(ThumbSide.Right, 0f, 0f).layout.strip.left, 0f)
        assertEquals(WIDTH, metrics(ThumbSide.Right, 0f, 0f).layout.strip.right, 0f)
        assertEquals(0f, metrics(ThumbSide.Left, 0f, 0f).layout.strip.left, 0f)
        assertEquals(STRIP_WIDTH, metrics(ThumbSide.Left, 0f, 0f).layout.strip.right, 0f)
    }

    private fun inWindow(height: Float, hasActionButton: Boolean = true) = homeMetrics(
        window = HomeWindow(WIDTH, height, 0f, 0f, topInset = 0f, bottomInset = NAV),
        entryCount = ENTRIES,
        stripWidth = STRIP_WIDTH,
        preferences = HomePreferences(),
        headerHeight = 0,
        requestedOffset = 0f,
        density = Density(DENSITY),
        hasActionButton = hasActionButton,
    )

    @Test
    fun aCompactWindowLetsTheRowsRunDownToTheNavigationBarBesideTheButton() {
        val compact = inWindow(HEIGHT)

        assertTrue(compact.compactHeight)
        assertEquals(NAV, compact.bottomClearance, 0f)
        assertEquals(SIDE_ZONE, compact.thumbSideClearance, 0f)
        // The rail still ends above the button that shares its corner; a pitch tighter than the glyph lifts it by
        // at most half a glyph so the last glyph stays clear of the button.
        val buttonTop = HEIGHT - NAV - BUTTON_ZONE
        assertTrue(compact.layout.geometry.bottom <= buttonTop)
        assertTrue(buttonTop - compact.layout.geometry.bottom < compact.layout.geometry.pitch)
    }

    @Test
    fun aCompactWindowShrinksTheMarginsAroundTheHeader() {
        val compact = inWindow(HEIGHT)
        val tall = inWindow(TALL)

        assertTrue(compact.headerMargin < tall.headerMargin)
        assertTrue(compact.headerGap < tall.headerGap)
        assertTrue(compact.topLine < tall.topLine)
    }

    @Test
    fun aTallWindowKeepsTheButtonZoneUnderTheRows() {
        val tall = inWindow(TALL)

        assertFalse(tall.compactHeight)
        assertEquals(NAV + BUTTON_ZONE, tall.bottomClearance, 0f)
        assertEquals(0f, tall.thumbSideClearance, 0f)
    }

    @Test
    fun withoutTheButtonACompactWindowKeepsNoRoomBesideTheRows() {
        assertEquals(0f, inWindow(HEIGHT, hasActionButton = false).thumbSideClearance, 0f)
    }

    private companion object {
        /** A landscape phone's window in pixels at 2x, with a 48 dp three-button navigation bar on one side. */
        const val WIDTH = 1440f
        const val HEIGHT = 720f
        const val DENSITY = 2f
        const val BAR = 96f
        const val STRIP_WIDTH = 96f
        const val EDGE_DISTANCE = 24f
        const val ENTRIES = 12
        const val TALL = 1600f
        const val NAV = 48f

        /** 88 dp and 96 dp at 2x: the Dast Button's zone above the bar and beside the rows. */
        const val BUTTON_ZONE = 176f
        const val SIDE_ZONE = 192f
    }
}

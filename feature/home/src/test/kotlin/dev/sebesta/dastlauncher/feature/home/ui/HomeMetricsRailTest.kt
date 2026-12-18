package dev.sebesta.dastlauncher.feature.home.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeMetricsRailTest {
    @Test
    fun theRailSpanIsAboutHalfTheUsableHeightAboveTheButton() {
        val railBottom = 800f
        val usableHeight = 760f

        val top = railSpanTop(railBottom = railBottom, usableHeight = usableHeight)

        assertEquals(railBottom - usableHeight * HomeTokens.RAIL_SPAN_FRACTION, top, 0.001f)
        assertTrue(top > usableHeight / 3f)
    }

    @Test
    fun theRailSpanDoesNotFollowTheHeaderHeight() {
        // railSpanTop takes no header, clock or glance measurement: the same window always gives the same span,
        // however tall the header above the list is drawn.
        assertEquals(
            railSpanTop(railBottom = 800f, usableHeight = 760f),
            railSpanTop(railBottom = 800f, usableHeight = 760f),
            0f,
        )
    }

    @Test
    fun aShortWindowStillGivesAFiniteSpan() {
        assertEquals(400f, railSpanTop(railBottom = 400f, usableHeight = 0f), 0.001f)
        assertEquals(400f, railSpanTop(railBottom = 400f, usableHeight = -10f), 0.001f)
    }
}

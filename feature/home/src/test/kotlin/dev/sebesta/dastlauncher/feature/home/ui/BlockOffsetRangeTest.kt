package dev.sebesta.dastlauncher.feature.home.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class BlockOffsetRangeTest {
    private fun range(windowHeight: Float = 2000f, topLine: Float = 700f, headerMargin: Float = 96f) =
        BlockOffsetRange.of(
            windowHeight = windowHeight,
            topInset = 72f,
            headerMargin = headerMargin,
            topGap = 12f,
            topLine = topLine,
            bottomClearance = 300f,
            minRoom = 336f,
            maxTopShare = 0.38f,
        )

    @Test
    fun upStopsJustUnderTheStatusBarAndDownWhereTheHeaderReachesItsShareOfTheWindow() {
        val range = range()

        assertEquals(-84f, range.min, 0.001f)
        assertEquals(2000f * 0.38f - 168f, range.max, 0.001f)
    }

    @Test
    fun aShortWindowKeepsRoomForTheFavourites() {
        assertEquals(1200f - 300f - 336f - 500f, range(windowHeight = 1200f, topLine = 500f).max, 0.001f)
    }

    @Test
    fun theDefaultPlaceIsAllowedEvenWhereNothingElseFits() {
        val range = range(windowHeight = 700f, topLine = 500f)

        assertEquals(0f, range.max, 0.001f)
        assertEquals(0f, range.clamp(400f), 0.001f)
    }

    @Test
    fun clampKeepsAnOffsetInside() {
        val range = range()

        assertEquals(range.min, range.clamp(-1000f), 0.001f)
        assertEquals(range.max, range.clamp(5000f), 0.001f)
        assertEquals(40f, range.clamp(40f), 0.001f)
    }
}

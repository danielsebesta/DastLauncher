package dev.sebesta.dastlauncher.feature.home.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ColumnLinesTest {
    private fun topLine(header: Float = 0f) = ColumnLines.topLine(
        topInset = 100f,
        usableHeight = 2000f,
        headerHeight = header,
        headerGap = 24f,
        share = 0.45f,
    )

    @Test
    fun theTopLineIsFortyFivePercentOfTheUsableHeightBelowTheStatusBar() {
        assertEquals(1000f, topLine(), 0.001f)
    }

    @Test
    fun aHeaderThatFitsDoesNotMoveTheTopLine() {
        assertEquals(1000f, topLine(header = 400f), 0.001f)
    }

    @Test
    fun aTallHeaderPushesTheTopLineDownSoNothingOverlaps() {
        assertEquals(100f + 1200f + 24f, topLine(header = 1200f), 0.001f)
    }

    @Test
    fun theFirstSectionStartsAtOrBelowTheBottomEdgeWhateverTheFavouriteCount() {
        val windowHeight = 2200f
        val topLine = 1000f
        val pitch = 168f
        (1..20).forEach { favourites ->
            val gap = ColumnLines.listGap(72f, windowHeight, topLine, favourites, pitch)

            assertTrue(topLine + favourites * pitch + gap >= windowHeight)
            assertTrue(gap >= 72f)
        }
    }

    @Test
    fun manyFavouritesKeepTheMinimumGap() {
        assertEquals(72f, ColumnLines.listGap(72f, 2200f, 1000f, favouriteCount = 20, rowPitch = 168f), 0f)
    }

    @Test
    fun withNoFavouritesTheListStartsAfterTheMinimumGap() {
        assertEquals(72f, ColumnLines.listGap(72f, 2200f, 1000f, favouriteCount = 0, rowPitch = 168f), 0f)
    }
}

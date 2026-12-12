package dev.sebesta.dastlauncher.feature.home.ui

import org.junit.Assert.assertEquals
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
}

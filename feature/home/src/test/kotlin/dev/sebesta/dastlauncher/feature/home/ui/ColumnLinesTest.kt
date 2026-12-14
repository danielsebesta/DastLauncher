package dev.sebesta.dastlauncher.feature.home.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class ColumnLinesTest {
    private fun topLine(header: Float) = ColumnLines.topLine(
        topInset = 100f,
        headerMargin = 64f,
        headerHeight = header,
        headerGap = 24f,
    )

    @Test
    fun theColumnStartsTheGapUnderAShortHeader() {
        assertEquals(100f + 64f + 200f + 24f, topLine(header = 200f), 0.001f)
    }

    @Test
    fun aTallerHeaderPushesTheColumnDownByExactlyAsMuch() {
        assertEquals(topLine(header = 200f) + 1000f, topLine(header = 1200f), 0.001f)
    }

    @Test
    fun withNoHeaderTheColumnStartsWhereTheHeaderWould() {
        assertEquals(100f + 64f, topLine(header = 0f), 0.001f)
    }
}

package dev.sebesta.dastlauncher.feature.apppopup.ui

import dev.sebesta.dastlauncher.feature.apppopup.RowProgress
import org.junit.Assert.assertEquals
import org.junit.Test

class ProgressPointsTest {
    @Test
    fun aPointOnTheBorderOfTwoSegmentsIsLeftOut() {
        val progress =
            RowProgress(fraction = 0.5f, segments = listOf(0.25f, 0.25f, 0.5f), points = listOf(0.25f, 0.75f))

        assertEquals(listOf(0.75f), progress.pointsInsideSegments())
    }

    @Test
    fun aPointAtTheVeryEndStays() {
        assertEquals(listOf(1f), RowProgress(1f, segments = listOf(1f), points = listOf(1f)).pointsInsideSegments())
    }

    @Test
    fun everyPointStaysWithoutSegments() {
        val progress = RowProgress(fraction = 0.5f, points = listOf(0.25f, 0.75f))

        assertEquals(listOf(0.25f, 0.75f), progress.pointsInsideSegments())
    }
}

package dev.sebesta.dastlauncher.feature.home.ui

import org.junit.Assert.assertEquals
import org.junit.Test

/** Progress → column/scrim mapping for predictive back; Robolectric cannot drive progressive back callbacks. */
class ColumnBackPreviewTest {

    @Test
    fun zeroProgressKeepsTheStartScroll() {
        assertEquals(ColumnBackPreview(4, 120), columnBackPreviewScroll(0f, startIndex = 4, startOffset = 120))
        assertEquals(ColumnBackPreview(0, 80), columnBackPreviewScroll(0f, startIndex = 0, startOffset = 80))
    }

    @Test
    fun fullProgressReachesRest() {
        assertEquals(ColumnBackPreview(0, 0), columnBackPreviewScroll(1f, startIndex = 4, startOffset = 120))
        assertEquals(ColumnBackPreview(0, 0), columnBackPreviewScroll(1f, startIndex = 0, startOffset = 80))
    }

    @Test
    fun halfProgressHalvesAnOffsetAtRestIndex() {
        assertEquals(ColumnBackPreview(0, 40), columnBackPreviewScroll(0.5f, startIndex = 0, startOffset = 80))
    }

    @Test
    fun halfProgressHalvesADeepIndexTowardRest() {
        assertEquals(ColumnBackPreview(2, 0), columnBackPreviewScroll(0.5f, startIndex = 4, startOffset = 120))
    }

    @Test
    fun progressIsClamped() {
        assertEquals(ColumnBackPreview(0, 0), columnBackPreviewScroll(2f, startIndex = 3, startOffset = 10))
        assertEquals(ColumnBackPreview(3, 10), columnBackPreviewScroll(-1f, startIndex = 3, startOffset = 10))
    }

    @Test
    fun scrimFadesWithBackProgress() {
        assertEquals(1f, scrimVisibleDuringBack(fraction = 1f, backProgress = 0f))
        assertEquals(0.5f, scrimVisibleDuringBack(fraction = 1f, backProgress = 0.5f), 0f)
        assertEquals(0f, scrimVisibleDuringBack(fraction = 1f, backProgress = 1f))
        assertEquals(0.25f, scrimVisibleDuringBack(fraction = 0.5f, backProgress = 0.5f), 0f)
    }
}

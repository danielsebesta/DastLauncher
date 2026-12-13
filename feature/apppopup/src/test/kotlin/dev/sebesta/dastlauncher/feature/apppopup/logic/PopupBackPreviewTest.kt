package dev.sebesta.dastlauncher.feature.apppopup.logic

import org.junit.Assert.assertEquals
import org.junit.Test

/** Progress → row-popup growth mapping; progressive back callbacks are not driven under Robolectric. */
class PopupBackPreviewTest {

    @Test
    fun zeroProgressKeepsTheCardFullyGrown() {
        assertEquals(1f, popupBackGrowth(0f, reducedMotion = false))
    }

    @Test
    fun fullProgressShrinksByTheBackShrinkFactor() {
        assertEquals(
            1f - PopupMetrics.ROW_POPUP_BACK_SHRINK,
            popupBackGrowth(1f, reducedMotion = false),
            0f,
        )
    }

    @Test
    fun halfProgressShrinksHalfway() {
        assertEquals(
            1f - 0.5f * PopupMetrics.ROW_POPUP_BACK_SHRINK,
            popupBackGrowth(0.5f, reducedMotion = false),
            0f,
        )
    }

    @Test
    fun reducedMotionIgnoresProgressUntilCommit() {
        assertEquals(1f, popupBackGrowth(0f, reducedMotion = true))
        assertEquals(1f, popupBackGrowth(0.8f, reducedMotion = true))
        assertEquals(1f, popupBackGrowth(1f, reducedMotion = true))
    }

    @Test
    fun progressIsClamped() {
        assertEquals(
            1f - PopupMetrics.ROW_POPUP_BACK_SHRINK,
            popupBackGrowth(2f, reducedMotion = false),
            0f,
        )
        assertEquals(1f, popupBackGrowth(-1f, reducedMotion = false))
    }
}

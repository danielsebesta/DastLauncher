package dev.sebesta.dastlauncher.feature.apppopup.logic

import androidx.compose.ui.geometry.Rect
import dev.sebesta.dastlauncher.feature.apppopup.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RowPopupFrameTest {
    private val safe = Rect(0f, 100f, 1000f, 1900f)
    private val span = 0f..1000f

    private fun frame(anchorTop: Float, height: Float, thumbSide: ThumbSide = ThumbSide.Right, width: Float = 400f) =
        rowPopupFrame(
            anchor = Rect(0f, anchorTop, 1000f, anchorTop + 150f),
            safe = safe,
            span = span,
            thumbSide = thumbSide,
            width = width,
            height = height,
        )

    @Test
    fun theCardsTopEdgeIsTheRowsTopEdgeAndItExtendsDownward() {
        val frame = frame(anchorTop = 600f, height = 500f)

        assertEquals(600f, frame.bounds.top, 0f)
        assertEquals(1100f, frame.bounds.bottom, 0f)
        assertFalse(frame.growsUp)
    }

    @Test
    fun whenItWouldNotFitBelowItsBottomEdgeIsTheRowsBottomEdgeAndItExtendsUpward() {
        val frame = frame(anchorTop = 1500f, height = 600f)

        assertEquals(1650f, frame.bounds.bottom, 0f)
        assertEquals(1050f, frame.bounds.top, 0f)
        assertTrue(frame.growsUp)
    }

    @Test
    fun itIsMovedOnlyAsFarAsNeededToStayInsideTheInsets() {
        val low = frame(anchorTop = 1750f, height = 600f)
        assertEquals(1900f, low.bounds.bottom, 0f)

        val high = frame(anchorTop = 120f, height = 1900f)
        assertEquals(100f, high.bounds.top, 0f)
        assertEquals(1900f, high.bounds.bottom, 0f)
    }

    @Test
    fun itSitsOnThePhysicalThumbSide() {
        assertEquals(1000f, frame(anchorTop = 600f, height = 100f, thumbSide = ThumbSide.Right).bounds.right, 0f)
        assertEquals(0f, frame(anchorTop = 600f, height = 100f, thumbSide = ThumbSide.Left).bounds.left, 0f)
    }

    @Test
    fun aFoldKeepsTheCardOnTheThumbSideOfTheHinge() {
        val safeSpan = 0f..1000f

        assertEquals(520f..1000f, thumbSpan(safeSpan, ThumbSide.Right, fold = 480f..520f))
        assertEquals(0f..480f, thumbSpan(safeSpan, ThumbSide.Left, fold = 480f..520f))
        assertEquals(safeSpan, thumbSpan(safeSpan, ThumbSide.Right, fold = null))
    }

    @Test
    fun aFoldThatLeavesNoRoomIsIgnored() {
        assertEquals(0f..1000f, thumbSpan(0f..1000f, ThumbSide.Right, fold = 0f..1000f))
    }
}

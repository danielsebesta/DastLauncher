package dev.sebesta.dastlauncher.feature.home.reorder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FavouriteDragMachineTest {
    private fun machine(
        fromIndex: Int = 1,
        heights: List<Float> = listOf(100f, 100f, 100f, 100f),
        armThreshold: Float = 10f,
    ) = FavouriteDragMachine(heights.size, fromIndex, heights, armThreshold)

    @Test
    fun aHoldWithinTheThresholdIsNotADragYet() {
        val drag = machine()

        assertEquals(1, drag.onDrag(10f))
        assertFalse(drag.dragging)
        assertNull(drag.commit())
    }

    @Test
    fun passingTheThresholdArmsTheDrag() {
        val drag = machine()

        drag.onDrag(-11f)

        assertTrue(drag.dragging)
    }

    @Test
    fun theTargetIsTheLastSiblingCentreCrossedMovingDown() {
        val drag = machine(fromIndex = 1)

        // The dragged centre starts at 150; the next centre is 250, the one after 350.
        assertEquals(1, drag.onDrag(99f))
        assertEquals(1, drag.onDrag(100f))
        assertEquals(2, drag.onDrag(101f))
        assertEquals(2, drag.onDrag(199f))
        assertEquals(3, drag.onDrag(201f))
    }

    @Test
    fun theTargetIsTheFirstSiblingCentreCrossedMovingUp() {
        val drag = machine(fromIndex = 2)

        // The dragged centre starts at 250; the centre above is 150, the one above that 50.
        assertEquals(2, drag.onDrag(-99f))
        assertEquals(2, drag.onDrag(-100f))
        assertEquals(1, drag.onDrag(-101f))
        assertEquals(0, drag.onDrag(-201f))
    }

    @Test
    fun variableHeightsMoveTheCrossingPoints() {
        // Centres at 25, 90 and 310: the tall last row is crossed late.
        val drag = machine(fromIndex = 0, heights = listOf(50f, 80f, 360f))

        assertEquals(0, drag.onDrag(60f))
        assertEquals(1, drag.onDrag(70f))
        assertEquals(1, drag.onDrag(280f))
        assertEquals(2, drag.onDrag(290f))
    }

    @Test
    fun theTargetClampsAtTheEndsOfTheBlock() {
        val first = machine(fromIndex = 0)
        val last = machine(fromIndex = 3)

        assertEquals(0, first.onDrag(-10_000f))
        assertEquals(3, last.onDrag(10_000f))
    }

    @Test
    fun liftingCommitsExactlyOneMove() {
        val drag = machine(fromIndex = 1)

        drag.onDrag(150f)

        assertEquals(1 to 2, drag.commit())
        assertNull(drag.commit())
    }

    @Test
    fun aDragThatReturnsHomeCommitsNothing() {
        val drag = machine(fromIndex = 1)

        drag.onDrag(150f)
        drag.onDrag(0f)

        assertNull(drag.commit())
    }

    @Test
    fun cancelRestoresTheOriginalSlotAndBlocksAnyCommit() {
        val drag = machine(fromIndex = 1)

        drag.onDrag(250f)
        drag.cancel()

        assertEquals(1, drag.targetIndex)
        assertEquals(0f, drag.displacementY, 0f)
        assertFalse(drag.dragging)
        assertNull(drag.commit())
    }

    @Test
    fun theDraggedRowIsDrawnWhereTheFingerPutItRelativeToItsPreviewSlot() {
        val drag = machine(fromIndex = 1)

        drag.onDrag(150f)

        // Wanted top is 100 + 150; the preview slot at index 2 starts after rows 0 and 2 (200).
        assertEquals(50f, drag.draggedTranslationY(), 0f)
    }
}

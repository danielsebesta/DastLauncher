package dev.sebesta.dastlauncher.core.gestures

import dev.sebesta.dastlauncher.core.model.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Test

class ThumbSideTest {
    @Test
    fun defaultIsRight() {
        assertEquals(ThumbSide.Right, ThumbSide.Default)
    }

    @Test
    fun rightDefaultMapsRightEdgeSwipeToTowardThumb() {
        assertEquals(LogicalSwipe.TowardThumb, logicalSwipe(PhysicalEdge.Right))
        assertEquals(LogicalSwipe.TowardOtherSide, logicalSwipe(PhysicalEdge.Left))
    }

    @Test
    fun leftMirrorSwapsRowSwipeMeaning() {
        assertEquals(
            LogicalSwipe.TowardThumb,
            logicalSwipe(PhysicalEdge.Left, ThumbSide.Left),
        )
        assertEquals(
            LogicalSwipe.TowardOtherSide,
            logicalSwipe(PhysicalEdge.Right, ThumbSide.Left),
        )
    }

    @Test
    fun railEdgeFollowsTheSameSetting() {
        assertEquals(PhysicalEdge.Right, thumbEdge())
        assertEquals(PhysicalEdge.Right, thumbEdge(ThumbSide.Right))
        assertEquals(PhysicalEdge.Left, thumbEdge(ThumbSide.Left))
    }
}

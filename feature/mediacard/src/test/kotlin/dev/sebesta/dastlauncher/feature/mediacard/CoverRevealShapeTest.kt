package dev.sebesta.dastlauncher.feature.mediacard

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CoverRevealShapeTest {
    private val size = Size(100f, 100f)

    @Test
    fun `the reveal starts empty at the side the new track comes from`() {
        val next = CoverRevealShape(0f, TrackChangeDirection.Next).revealBounds(size)
        val previous = CoverRevealShape(0f, TrackChangeDirection.Previous).revealBounds(size)

        assertEquals(0f, next.width)
        assertEquals(Offset(0f, 50f), next.center)
        assertEquals(Offset(100f, 50f), previous.center)
    }

    @Test
    fun `the finished reveal reaches the farthest corner`() {
        val bounds = CoverRevealShape(1f, TrackChangeDirection.Next).revealBounds(size)
        val corner = Offset(100f, 0f)

        assertTrue((corner - bounds.center).getDistance() <= bounds.width / 2 + 0.01f)
    }
}

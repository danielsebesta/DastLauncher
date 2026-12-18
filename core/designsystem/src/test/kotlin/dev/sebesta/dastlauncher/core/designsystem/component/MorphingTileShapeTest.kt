package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The outline itself needs Android graphics, so these tests read [MorphingTileShape.corners] — the same read
 * `createOutline` makes in the draw phase — and leave the rounded outline to `RoundedCornerShape`.
 */
class MorphingTileShapeTest {
    @Test
    fun `one stable shape follows the corner state when its corners are read`() {
        val topStart = mutableStateOf(4.dp)
        val shape = MorphingTileShape(topStart, mutableStateOf(4.dp), mutableStateOf(4.dp), mutableStateOf(20.dp))

        assertEquals(4.dp, shape.corners().topStart)
        topStart.value = 32.dp

        assertEquals(32.dp, shape.corners().topStart)
        assertEquals(20.dp, shape.corners().bottomStart)
    }

    @Test
    fun `a spring overshoot below zero never makes a negative corner`() {
        val shape = MorphingTileShape(
            mutableStateOf((-2).dp),
            mutableStateOf(0.dp),
            mutableStateOf(0.dp),
            mutableStateOf(0.dp),
        )

        assertTrue(shape.corners().topStart >= 0.dp)
    }

    @Test
    fun `start and end corners stay distinct for the shape to mirror in RTL`() {
        val shape = MorphingTileShape(
            mutableStateOf(20.dp),
            mutableStateOf(4.dp),
            mutableStateOf(4.dp),
            mutableStateOf(20.dp),
        )

        val corners = shape.corners()

        assertEquals(20.dp, corners.topStart)
        assertEquals(4.dp, corners.topEnd)
        assertEquals(4.dp, corners.bottomEnd)
        assertEquals(20.dp, corners.bottomStart)
    }
}

package dev.sebesta.dastlauncher.core.designsystem.motion

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.snap
import androidx.compose.ui.graphics.TransformOrigin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpatialTransitionsTest {
    @Test
    fun `thumb edge origin sits on the physical thumb side at the finger height`() {
        assertEquals(TransformOrigin(pivotFractionX = 1f, pivotFractionY = 0.5f), thumbEdgeOrigin(true))
        assertEquals(TransformOrigin(pivotFractionX = 0f, pivotFractionY = 0.5f), thumbEdgeOrigin(false))
    }

    @Test
    fun `thumb corner origin is the bottom corner on the thumb side`() {
        assertEquals(TransformOrigin(pivotFractionX = 1f, pivotFractionY = 1f), thumbCornerOrigin(true))
        assertEquals(TransformOrigin(pivotFractionX = 0f, pivotFractionY = 1f), thumbCornerOrigin(false))
    }

    @Test
    fun `top start origin follows the reading direction`() {
        assertEquals(TransformOrigin(pivotFractionX = 0f, pivotFractionY = 0f), topStartOrigin(isRtl = false))
        assertEquals(TransformOrigin(pivotFractionX = 1f, pivotFractionY = 0f), topStartOrigin(isRtl = true))
    }

    @Test
    fun `hidden scales stay a breath, never a collapse`() {
        assertTrue(SPATIAL_HIDDEN_SCALE in 0.9f..0.99f)
        assertTrue(SPATIAL_PHASE_SCALE in SPATIAL_HIDDEN_SCALE..0.99f)
        assertTrue(SPATIAL_OVERLAY_SCALE in 0.85f..SPATIAL_HIDDEN_SCALE)
    }

    @Test
    fun `spatial transitions are real transitions, not the empty ones`() {
        // Snap specs stand in for the reduced-motion scheme: the builders must still compose a transition, which
        // then finishes in the same frame instead of being dropped or replaced by a timed fade.
        val enter = spatialFadeIn(effects = snap(), spatial = snap(), transformOrigin = thumbCornerOrigin(true))
        val exit = spatialFadeOut(effects = snap(), spatial = snap(), transformOrigin = thumbCornerOrigin(true))
        assertNotEquals(EnterTransition.None, enter)
        assertNotEquals(ExitTransition.None, exit)
        assertNotEquals(EnterTransition.None, spatialSlideInVertically(snap(), snap()) { -it })
        assertNotEquals(ExitTransition.None, spatialSlideOutVertically(snap(), snap()) { -it })
        assertNotEquals(EnterTransition.None, spatialSlideInHorizontally(snap(), snap()) { it / 4 })
        assertNotEquals(ExitTransition.None, spatialSlideOutHorizontally(snap(), snap()) { it / 4 })
    }
}

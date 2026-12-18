package dev.sebesta.dastlauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ThumbSideTest {
    @Test
    fun `the default thumb side is right in every locale`() {
        assertEquals(ThumbSide.Right, ThumbSide.Default)
    }

    @Test
    fun `a right thumb moves inward to the left and toward its edge to the right`() {
        assertEquals(-1f, ThumbSide.Right.inwardSign, 0f)
        assertEquals(1f, ThumbSide.Right.edgeSign, 0f)
    }

    @Test
    fun `a left thumb moves inward to the right and toward its edge to the left`() {
        assertEquals(1f, ThumbSide.Left.inwardSign, 0f)
        assertEquals(-1f, ThumbSide.Left.edgeSign, 0f)
    }

    @Test
    fun `the edge sign is always the exact opposite of the inward sign`() {
        for (side in ThumbSide.entries) {
            assertEquals(-side.inwardSign, side.edgeSign, 0f)
            assertEquals(1f, side.inwardSign * side.inwardSign, 0f)
        }
    }

    @Test
    fun `the two thumb sides mirror each other`() {
        assertEquals(-ThumbSide.Left.inwardSign, ThumbSide.Right.inwardSign, 0f)
        assertEquals(-ThumbSide.Left.edgeSign, ThumbSide.Right.edgeSign, 0f)
    }
}

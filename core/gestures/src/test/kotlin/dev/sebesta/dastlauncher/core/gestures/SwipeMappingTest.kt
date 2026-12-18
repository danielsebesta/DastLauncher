package dev.sebesta.dastlauncher.core.gestures

import dev.sebesta.dastlauncher.core.model.ThumbSide
import org.junit.Assert.assertEquals
import org.junit.Test

class SwipeMappingTest {
    @Test
    fun `the rail sits on the thumb's own physical edge`() {
        assertEquals(PhysicalEdge.Left, thumbEdge(ThumbSide.Left))
        assertEquals(PhysicalEdge.Right, thumbEdge(ThumbSide.Right))
    }

    @Test
    fun `the default thumb edge is the right edge`() {
        assertEquals(PhysicalEdge.Right, thumbEdge())
        assertEquals(thumbEdge(ThumbSide.Default), thumbEdge())
    }

    @Test
    fun `a swipe toward the thumb edge is toward the thumb for both sides`() {
        assertEquals(LogicalSwipe.TowardThumb, logicalSwipe(PhysicalEdge.Left, ThumbSide.Left))
        assertEquals(LogicalSwipe.TowardThumb, logicalSwipe(PhysicalEdge.Right, ThumbSide.Right))
    }

    @Test
    fun `a swipe away from the thumb edge is toward the other side for both sides`() {
        assertEquals(LogicalSwipe.TowardOtherSide, logicalSwipe(PhysicalEdge.Right, ThumbSide.Left))
        assertEquals(LogicalSwipe.TowardOtherSide, logicalSwipe(PhysicalEdge.Left, ThumbSide.Right))
    }

    @Test
    fun `the default logical swipe is read against a right thumb`() {
        assertEquals(LogicalSwipe.TowardThumb, logicalSwipe(PhysicalEdge.Right))
        assertEquals(LogicalSwipe.TowardOtherSide, logicalSwipe(PhysicalEdge.Left))
    }
}

package dev.sebesta.dastlauncher.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WallpaperTimeDimTest {
    private val dim = WallpaperTimeDim(enabled = true)

    @Test
    fun `disabled or daytime means no dimming`() {
        assertEquals(0f, WallpaperTimeDim(enabled = false).dimAt(0), EPS)
        assertEquals(0f, dim.dimAt(12 * 60), EPS)
        assertEquals(0f, dim.dimAt(-1), EPS)
    }

    @Test
    fun `deep night reaches max dim across midnight`() {
        assertEquals(WallpaperTimeDim.DEFAULT_MAX_DIM, dim.dimAt(0), EPS)
        assertEquals(WallpaperTimeDim.DEFAULT_MAX_DIM, dim.dimAt(23 * 60), EPS)
        assertEquals(WallpaperTimeDim.DEFAULT_MAX_DIM, dim.dimAt(3 * 60), EPS)
    }

    @Test
    fun `edges ease in without a step`() {
        val atStart = dim.dimAt(WallpaperTimeDim.DEFAULT_NIGHT_START)
        val partway = dim.dimAt(WallpaperTimeDim.DEFAULT_NIGHT_START + 20)
        val full = dim.dimAt(WallpaperTimeDim.DEFAULT_NIGHT_START + WallpaperTimeDim.DEFAULT_FADE_MINUTES)
        assertEquals(0f, atStart, EPS)
        assertTrue(partway > 0f && partway < full)
        // Smoothstep midpoint is exactly half of max.
        val midpoint = dim.dimAt(
            WallpaperTimeDim.DEFAULT_NIGHT_START + WallpaperTimeDim.DEFAULT_FADE_MINUTES / 2,
        )
        assertTrue(midpoint < WallpaperTimeDim.DEFAULT_MAX_DIM * 0.6f)
        // Morning edge mirrors the evening edge.
        val morning = dim.dimAt(WallpaperTimeDim.DEFAULT_NIGHT_END - 20)
        assertEquals(partway, morning, EPS)
    }

    @Test
    fun `zero fade is a hard window and empty window never dims`() {
        val hard = dim.copy(fadeMinutes = 0)
        assertEquals(WallpaperTimeDim.DEFAULT_MAX_DIM, hard.dimAt(23 * 60), EPS)
        val empty = dim.copy(nightStartMinute = 600, nightEndMinute = 600)
        assertEquals(0f, empty.dimAt(600), EPS)
    }

    private companion object {
        const val EPS: Float = 0.001f
    }
}

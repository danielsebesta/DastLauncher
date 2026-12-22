package dev.sebesta.dastlauncher.feature.home.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class ReorderScrollZonesTest {
    private val zones = ReorderScrollZones(top = 100f, bottom = 900f, step = 12f)

    @Test
    fun `the column scrolls towards the edge the row is held at`() {
        assertEquals(-12f, zones.speedAt(80f))
        assertEquals(12f, zones.speedAt(950f))
    }

    @Test
    fun `the column rests while the row is in the middle or let go`() {
        assertEquals(0f, zones.speedAt(500f))
        assertEquals(0f, zones.speedAt(null))
    }
}

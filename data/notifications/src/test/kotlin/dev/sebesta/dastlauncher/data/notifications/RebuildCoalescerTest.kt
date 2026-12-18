package dev.sebesta.dastlauncher.data.notifications

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The burst rule the listener's resync relies on: queued work plus at most one owed pass. */
internal class RebuildCoalescerTest {
    @Test
    fun `the first offer drains and repeats during it fold into one more pass`() {
        val coalescer = RebuildCoalescer()

        assertTrue(coalescer.offer())
        assertFalse(coalescer.offer())
        assertFalse(coalescer.offer())

        assertTrue(coalescer.passDone())
        assertFalse(coalescer.passDone())

        assertTrue(coalescer.offer())
        assertFalse(coalescer.offer())
        assertTrue(coalescer.passDone())
    }

    @Test
    fun `a drain with nothing folded into it owes no second pass`() {
        val coalescer = RebuildCoalescer()

        assertTrue(coalescer.offer())
        assertFalse(coalescer.passDone())

        assertTrue(coalescer.offer())
        assertFalse(coalescer.offer())
        assertTrue(coalescer.passDone())
        assertFalse(coalescer.passDone())
    }

    @Test
    fun `reset drops the queued pass so the next offer drains again`() {
        val coalescer = RebuildCoalescer()

        assertTrue(coalescer.offer())
        coalescer.reset()

        assertTrue(coalescer.offer())
        assertFalse(coalescer.passDone())
    }
}

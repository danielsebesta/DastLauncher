package dev.sebesta.dastlauncher.feature.search

import org.junit.Assert.assertEquals
import org.junit.Test

/** Rule 5: the text of a closed search comes back for thirty seconds and no longer, and never reaches the disk. */
class SearchTextMemoryTest {
    private var now = 0L
    private val memory = SearchTextMemory { now }

    @Test
    fun `a text that was just closed comes back`() {
        memory.remember("maps")

        assertEquals("maps", memory.restore())
    }

    @Test
    fun `a text closed less than thirty seconds ago still comes back`() {
        memory.remember("maps")
        now = 29_999

        assertEquals("maps", memory.restore())
    }

    @Test
    fun `a text closed thirty seconds ago is gone`() {
        memory.remember("maps")
        now = 30_000

        assertEquals("", memory.restore())
    }

    @Test
    fun `nothing comes back when nothing was closed`() {
        assertEquals("", memory.restore())
    }

    @Test
    fun `an empty field leaves nothing to come back`() {
        memory.remember("maps")
        memory.remember("")

        assertEquals("", memory.restore())
    }

    @Test
    fun `the thirty seconds start again at the last close`() {
        memory.remember("maps")
        now = 20_000
        memory.remember("maps")
        now = 40_000

        assertEquals("maps", memory.restore())
    }
}

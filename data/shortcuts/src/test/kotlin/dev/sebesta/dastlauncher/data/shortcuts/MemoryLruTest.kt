package dev.sebesta.dastlauncher.data.shortcuts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MemoryLruTest {
    private val lru = MemoryLru<String, String>(budget = 3) { it.length }

    @Test
    fun theEntryUsedLongestAgoGoesFirstWhenTheBudgetIsFull() {
        lru.put("a", "1")
        lru.put("b", "1")
        lru.put("c", "1")
        lru["a"]

        lru.put("d", "1")

        assertEquals("1", lru["a"])
        assertNull(lru["b"])
        assertEquals("1", lru["d"])
    }

    @Test
    fun replacingAnEntryCountsOnlyItsNewSize() {
        lru.put("a", "111")
        lru.put("a", "1")
        lru.put("b", "11")

        assertEquals("1", lru["a"])
        assertEquals("11", lru["b"])
    }

    @Test
    fun removeIfDropsMatchingKeysAndFreesTheirBudget() {
        lru.put("pkg/a", "1")
        lru.put("pkg/b", "1")
        lru.put("other/a", "1")

        lru.removeIf { it.startsWith("pkg/") }
        lru.put("next/a", "11")

        assertNull(lru["pkg/a"])
        assertEquals("1", lru["other/a"])
        assertEquals("11", lru["next/a"])
    }
}

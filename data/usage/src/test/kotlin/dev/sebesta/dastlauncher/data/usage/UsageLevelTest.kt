package dev.sebesta.dastlauncher.data.usage

import org.junit.Assert.assertEquals
import org.junit.Test

class UsageLevelTest {
    @Test
    fun `level boundaries follow the spec`() {
        val expected = listOf(
            0.0 to 0, 0.99 to 0, 1.0 to 1, 2.99 to 1, 3.0 to 2, 6.99 to 2,
            7.0 to 3, 14.99 to 3, 15.0 to 4, 30.99 to 4, 31.0 to 5, 1000.0 to 5,
        )
        expected.forEach { (score, level) -> assertEquals("score $score", level, UsageLevel.fromScore(score)) }
    }

    @Test
    fun `favourite floor lifts level 0 to 1 and never lowers a level`() {
        val key = UsageKey(UsageKind.App, "a/b")
        val snapshot = UsageSnapshot(mapOf(UsageKey(UsageKind.App, "c/d") to UsageRecord(8.0, 0)))
        assertEquals(1, snapshot.level(key, floor = UsageLevel.FAVOURITE_FLOOR))
        assertEquals(0, snapshot.level(key))
        assertEquals(3, snapshot.level(UsageKey(UsageKind.App, "c/d"), floor = UsageLevel.FAVOURITE_FLOOR))
    }

    @Test
    fun `scores far above the top bound stay at the maximum level`() {
        assertEquals(UsageLevel.MAX, UsageLevel.fromScore(1_000_000.0))
        assertEquals(UsageLevel.MAX, UsageLevel.fromScore(Double.POSITIVE_INFINITY))
    }

    @Test
    fun `negative and NaN scores are level zero`() {
        assertEquals(0, UsageLevel.fromScore(-1.0))
        assertEquals(0, UsageLevel.fromScore(Double.NaN))
    }

    @Test
    fun `the favourite floor is the first level above zero and the maximum is five`() {
        assertEquals(1, UsageLevel.FAVOURITE_FLOOR)
        assertEquals(5, UsageLevel.MAX)
    }
}

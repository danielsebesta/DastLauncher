package dev.sebesta.dastlauncher.data.usage

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InMemoryUsageStoreTest {
    private var now = 0L
    private var speed = RankingSpeed.Normal
    private val store = InMemoryUsageStore(clock = { now }, speed = { speed })
    private val key = UsageKey(UsageKind.App, "com.example/.Main")

    private fun days(count: Int) = count * 86_400_000L

    private suspend fun open(times: Int, target: UsageKey = key) = repeat(times) { store.recordOpen(target) }

    @Test
    fun `one opening gives level 1 and three give level 2`() = runTest {
        open(1)
        assertEquals(1, store.snapshot().level(key))
        open(2)
        assertEquals(2, store.snapshot().level(key))
    }

    @Test
    fun `one opening never raises an item by more than one level`() = runTest {
        repeat(80) {
            val before = store.snapshot().level(key)
            store.recordOpen(key)
            val after = store.snapshot().level(key)
            assertEquals(true, after - before <= 1)
        }
    }

    @Test
    fun `score halves every half life at each speed`() = runTest {
        val speeds = listOf(RankingSpeed.Slowly to 30, RankingSpeed.Normal to 14, RankingSpeed.Quickly to 4)
        speeds.forEach { (setting, d) ->
            speed = setting
            store.clear()
            now = 0
            open(8)
            now = days(d)
            assertEquals(2, store.snapshot().level(key))
            now = days(d) * 2
            assertEquals(1, store.snapshot().level(key))
        }
    }

    @Test
    fun `daily use settles near level 4 and weekly use near level 1 or 2 at normal speed`() = runTest {
        repeat(120) {
            store.recordOpen(key)
            now += days(1)
        }
        assertEquals(4, store.snapshot().level(key))
        val weekly = UsageKey(UsageKind.App, "weekly")
        repeat(40) {
            store.recordOpen(weekly)
            now += days(7)
        }
        assertEquals(true, store.snapshot().level(weekly) in 1..2)
    }

    @Test
    fun `off records nothing and deletes what was recorded`() = runTest {
        open(5)
        speed = RankingSpeed.Off
        open(5)
        assertEquals(0, store.snapshot().level(key))
        speed = RankingSpeed.Normal
        assertEquals(0, store.snapshot().level(key))
    }

    @Test
    fun `private space items are never recorded`() = runTest {
        val private = UsageKey(UsageKind.App, "secret", ProfileKind.Private)
        open(10, private)
        assertEquals(0, store.snapshot().level(private))
        assertNull(store.snapshot().lastUsedMillis(private))
    }

    @Test
    fun `clear returns every item to level 0`() = runTest {
        open(10)
        store.clear()
        assertEquals(0, store.snapshot().level(key))
    }

    @Test
    fun `work and personal records are separate`() = runTest {
        open(3)
        assertEquals(0, store.snapshot().level(key.copy(profile = ProfileKind.Work)))
    }

    @Test
    fun `a first open scores one and stamps the moment`() = runTest {
        now = 1_000L
        store.recordOpen(key)
        val snapshot = store.snapshot()
        assertEquals(1, snapshot.level(key))
        assertEquals(1_000L, snapshot.lastUsedMillis(key))
    }

    @Test
    fun `an open after one half life adds one to the decayed score and moves the stamp`() = runTest {
        open(2)
        now = days(14)
        store.recordOpen(key)
        // Decayed 2 -> 1, plus the new open -> 2: level 1, and the stamp moves to now.
        val snapshot = store.snapshot()
        assertEquals(1, snapshot.level(key))
        assertEquals(now, snapshot.lastUsedMillis(key))
    }

    @Test
    fun `snapshot decays to now without consuming the stored score`() = runTest {
        open(3)
        now = days(14)
        assertEquals(1, store.snapshot().level(key))
        assertEquals(1, store.snapshot().level(key))
        now = 0L
        assertEquals(2, store.snapshot().level(key))
    }

    @Test
    fun `clear deletes records of every kind`() = runTest {
        val setting = UsageKey(UsageKind.Setting, "theme")
        open(3)
        store.recordOpen(setting)
        store.clear()
        val snapshot = store.snapshot()
        assertEquals(0, snapshot.level(key))
        assertNull(snapshot.lastUsedMillis(setting))
    }
}

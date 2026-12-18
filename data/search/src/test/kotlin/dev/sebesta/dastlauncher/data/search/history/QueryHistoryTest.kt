package dev.sebesta.dastlauncher.data.search.history

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QueryHistoryTest {
    private val day = 24L * 60 * 60 * 1000
    private val now = 1_800_000_000_000L
    private val on = QueryHistoryConfig(enabled = true, maxEntries = 3, retentionDays = 90)

    @Test
    fun `nothing is kept while disabled, and switching off erases`() {
        val off = QueryHistory.empty()
        assertTrue(off.record("banka", now).entries.isEmpty())
        assertTrue(off.suggestions("", now).isEmpty())

        val kept = QueryHistory.empty(on).record("banka", now)
        assertEquals(1, kept.entries.size)
        val switchedOff = kept.withConfig(on.copy(enabled = false))
        assertTrue(switchedOff.entries.isEmpty())
        // Switching back on starts empty: the erased queries do not come back.
        assertTrue(switchedOff.withConfig(on).entries.isEmpty())
    }

    @Test
    fun `commands, addresses and phone-shaped text are refused`() {
        var history = QueryHistory.empty(on)
        for (text in listOf("/settings", "daniel@example.cz", "777 123 456", "+420777123456", "x")) {
            history = history.record(text, now)
        }
        assertTrue(history.entries.isEmpty())
    }

    @Test
    fun `recording folds duplicates and counts them`() {
        val history = QueryHistory.empty(on)
            .record("Práce", now - day)
            .record("prace", now)
        val entry = history.entries.single()
        assertEquals("prace", entry.text)
        assertEquals(2, entry.count)
        assertEquals(now, entry.lastUsedMillis)
    }

    @Test
    fun `suggestions match by folded prefix and rank decayed frequency first`() {
        var history = QueryHistory.empty(on.copy(maxEntries = 50))
        repeat(8) { history = history.record("banka", now - 20 * day) }
        history = history.record("barvy", now)
        history = history.record("mail", now + 1000)
        assertEquals(listOf("banka", "barvy"), history.suggestions("ba", now).map { it.text })
        assertEquals(listOf("mail"), history.recent(now, limit = 1).map { it.text })
    }

    @Test
    fun `expired entries go, the cap drops the weakest, delete and clear work`() {
        var history = QueryHistory.empty(on)
        history = history.record("stary", now - 100 * day)
        history = history.record("banka", now)
        assertEquals(listOf("banka"), history.entries.map { it.text })

        history = history.record("mail", now + 1000).record("mapy", now).record("hudba", now)
        assertEquals(3, history.entries.size)
        assertTrue(history.entries.any { it.text == "hudba" })

        assertEquals(2, history.delete("HUDBA").entries.size)
        assertTrue(history.clear().entries.isEmpty())
        assertTrue(history.clear().config.enabled)
    }

    @Test
    fun `encode and decode round trip, disabled config reads empty`() {
        val history = QueryHistory.empty(on).record("banka", now).record("mail", now - day)
        val decoded = QueryHistory.decode(history.encode() + "\nbad\tline", on)
        assertEquals(history.entries.toSet(), decoded.entries.toSet())
        assertTrue(QueryHistory.decode(history.encode(), QueryHistoryConfig()).entries.isEmpty())
    }
}

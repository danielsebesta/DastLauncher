package dev.sebesta.dastlauncher.data.search.tools

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class DateOffsetToolTest {
    // 2026-12-17 in Prague.
    private val tool = DateOffsetTool(
        Clock.fixed(Instant.parse("2026-12-17T12:00:00Z"), ZoneId.of("Europe/Prague")),
        ZoneId.of("Europe/Prague"),
    )

    @Test
    fun `offsets ahead and behind, Czech and English`() {
        assertEquals(LocalDate.of(2027, 1, 16), tool.answer("za 30 dní")?.date)
        assertEquals(30L, tool.answer("za 30 dní")?.dayOffset)
        assertEquals(LocalDate.of(2026, 12, 31), tool.answer("datum za 2 týdny")?.date)
        assertEquals(LocalDate.of(2026, 12, 3), tool.answer("před 2 týdny")?.date)
        assertEquals(LocalDate.of(2027, 1, 16), tool.answer("in 30 days")?.date)
        assertEquals(LocalDate.of(2026, 12, 3), tool.answer("2 weeks ago")?.date)
        assertEquals(LocalDate.of(2027, 3, 17), tool.answer("za 3 měsíce")?.date)
        assertEquals(LocalDate.of(2027, 12, 17), tool.answer("za 1 rok")?.date)
    }

    @Test
    fun `distance to a named day`() {
        val christmas = tool.answer("kolik dní do 24. 12. 2026")
        assertEquals(LocalDate.of(2026, 12, 24), christmas?.date)
        assertEquals(7L, christmas?.dayOffset)
        assertEquals(7L, tool.answer("days until 2026-12-24")?.dayOffset)
        assertEquals(-350L, tool.answer("kolik dní od 1. 1. 2026")?.dayOffset)
    }

    @Test
    fun `a bare quantity, a bare tomorrow and nonsense are not date questions`() {
        assertNull(tool.answer("30 dní"))
        assertNull(tool.answer("zítra"))
        assertNull(tool.answer("tomorrow"))
        assertNull(tool.answer("za 999999 dní"))
        assertNull(tool.answer("kolik dní do 32. 13. 2026"))
        assertNull(tool.answer("banka"))
    }
}

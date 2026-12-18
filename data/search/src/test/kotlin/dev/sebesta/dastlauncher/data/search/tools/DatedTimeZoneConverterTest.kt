package dev.sebesta.dastlauncher.data.search.tools

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

class DatedTimeZoneConverterTest {
    private val prague = ZoneId.of("Europe/Prague")

    private fun converter(instant: String) = DatedTimeZoneConverter(
        Clock.fixed(Instant.parse(instant), prague),
        prague,
    )

    @Test
    fun `a dated clock time converts on that date, summer time included`() {
        val winter = converter("2026-01-15T12:00:00Z")
        assertEquals("07:00", winter.convert("15:00 Tokyo zítra")?.time)
        assertEquals("07:00", winter.convert("15:00 Tokyo tomorrow")?.time)
        assertEquals("07:00", winter.convert("15:00 Tokyo 2026-01-16")?.time)
        // London is one hour behind Prague in winter, and still one in summer: both move.
        assertEquals("10:00", winter.convert("9:00 London 2026-01-16")?.time)
        val summer = converter("2026-07-15T12:00:00Z")
        assertEquals("10:00", summer.convert("9:00 London 2026-07-16")?.time)
        // Tokyo does not move: the same wall time is an hour earlier in Prague in summer.
        assertEquals("08:00", summer.convert("15:00 Tokyo 2026-07-16")?.time)
    }

    @Test
    fun `an explicit target and a yesterday work`() {
        val winter = converter("2026-01-15T12:00:00Z")
        assertEquals("16:00", winter.convert("3pm london tomorrow to prague")?.time)
        assertEquals("07:00", winter.convert("15:00 Tokyo včera")?.time)
    }

    @Test
    fun `undated questions stay with the undated converter`() {
        val winter = converter("2026-01-15T12:00:00Z")
        assertNull(winter.convert("15:00 Tokyo"))
        assertNull(winter.convert("time in Tokyo"))
        assertNull(winter.convert("15:00 Tokyo 2026-13-40"))
    }

    @Test
    fun `the difference between two places is signed minutes, today`() {
        val winter = converter("2026-01-15T12:00:00Z")
        assertEquals(8 * 60, winter.difference("rozdíl Praha Tokio")?.minutes)
        assertEquals(-8 * 60, winter.difference("rozdíl Tokio Praha")?.minutes)
        assertEquals(8 * 60, winter.difference("time difference Prague Tokyo")?.minutes)
        val summer = converter("2026-07-15T12:00:00Z")
        assertEquals(7 * 60, summer.difference("rozdíl Praha Tokio")?.minutes)
        assertNull(winter.difference("rozdíl Praha"))
        assertNull(winter.difference("Praha Tokio"))
    }
}

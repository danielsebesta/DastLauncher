package dev.sebesta.dastlauncher.data.search.tools

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

class TimeZoneConverterTest {
    private val prague = ZoneId.of("Europe/Prague")
    private val utc = ZoneOffset.UTC

    @Test
    fun `a time in a city is shown in the device zone`() {
        val winter = converter("2026-01-15T12:00:00Z", prague)
        val tokyo = winter.convert("15:00 Tokyo")
        assertEquals("07:00", tokyo?.time)
        assertEquals(0, tokyo?.dayOffset)
        assertEquals("07:00", winter.convert("15:00 Tokio")?.time)
        assertEquals("07:00", winter.convert("15:00 tokio")?.time)
    }

    @Test
    fun `the result follows the clock format of the device`() {
        val twelveHours = TimeZoneConverter(
            clock = Clock.fixed(Instant.parse("2026-01-15T12:00:00Z"), prague),
            clockFormat = { DateTimeFormatter.ofPattern("h:mm a", Locale.US) },
        )

        assertEquals("4:00 PM", twelveHours.convert("15:00 UTC")?.time)
    }

    @Test
    fun `an explicit target converts between the two places`() {
        val winter = converter("2026-01-15T12:00:00Z", prague)
        assertEquals("16:00", winter.convert("3pm london to prague")?.time)
        assertEquals(0, winter.convert("3pm london to prague")?.dayOffset)
        assertEquals("16:00", winter.convert("15:00 UTC to CET")?.time)
        assertEquals("16:00", winter.convert("15:00 utc to cet")?.time)
    }

    @Test
    fun `CET follows Prague and moves forward in summer`() {
        val summer = converter("2026-07-15T12:00:00Z", prague)
        assertEquals("17:00", summer.convert("15:00 UTC to CET")?.time)
        assertEquals("16:00", summer.convert("3pm london to prague")?.time)
    }

    @Test
    fun `time in a place is the current instant there and the day offset against the device`() {
        val late = converter("2026-01-15T23:30:00Z", prague)
        val newYork = late.convert("čas v New Yorku")
        assertEquals("18:30", newYork?.time)
        assertEquals(-1, newYork?.dayOffset)
        assertEquals("18:30", late.convert("cas v new yorku")?.time)

        val afternoon = converter("2026-01-15T14:00:00Z", prague)
        val sydney = afternoon.convert("time in sydney")
        assertEquals("01:00", sydney?.time)
        assertEquals(1, sydney?.dayOffset)
        assertEquals("01:00", afternoon.convert("time in Sydney")?.time)
    }

    @Test
    fun `a region id is accepted beside the city table`() {
        val winter = converter("2026-01-15T12:00:00Z", utc)
        assertEquals("14:00", winter.convert("15:00 Europe/Prague")?.time)
        assertEquals("14:00", winter.convert("15:00 europe/prague")?.time)
    }

    @Test
    fun `a clock time can fall on the next day`() {
        val evening = converter("2026-01-15T20:00:00Z", prague)
        val losAngeles = evening.convert("23:30 Los Angeles")
        assertEquals("08:30", losAngeles?.time)
        assertEquals(1, losAngeles?.dayOffset)
    }

    @Test
    fun `a gap in the spring-forward moves to the later offset`() {
        val transition = converter("2026-03-08T15:00:00Z", utc)
        val gap = transition.convert("2:30 New York")
        assertEquals("07:30", gap?.time)
        assertEquals(0, gap?.dayOffset)
    }

    @Test
    fun `an overlap in the fall-back keeps the earlier offset`() {
        val transition = converter("2026-11-01T15:00:00Z", utc)
        assertEquals("05:30", transition.convert("1:30 New York")?.time)
        assertEquals("05:30", transition.convert("1:30 America/New_York")?.time)
    }

    @Test
    fun `noon and midnight follow the twelve-hour clock`() {
        val winter = converter("2026-01-15T12:00:00Z", utc)
        assertEquals("00:00", winter.convert("12am UTC")?.time)
        assertEquals("12:00", winter.convert("12pm UTC")?.time)
        assertEquals("15:00", winter.convert("3 pm UTC")?.time)
    }

    @Test
    fun `text that is not a time zone question is left alone`() {
        val winter = converter("2026-01-15T12:00:00Z", prague)
        assertNull(winter.convert("hello"))
        assertNull(winter.convert("15:00"))
        assertNull(winter.convert("!yt cats"))
        assertNull(winter.convert("5 km to mi"))
        assertNull(winter.convert("time in Narnia"))
        assertNull(winter.convert("15:00pm Tokyo"))
    }

    private fun converter(instant: String, device: ZoneId) =
        TimeZoneConverter(Clock.fixed(Instant.parse(instant), utc), device)
}

package dev.sebesta.dastlauncher.data.notifications

import dev.sebesta.dastlauncher.core.model.NoticeSnooze
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Duration
import java.time.ZonedDateTime

class NoticeSnoozeTest {
    @Test
    fun eveningUsesTheNextLocalSixEvenAcrossADaylightSavingChange() {
        val now = ZonedDateTime.parse("2026-03-28T17:30:00+01:00[Europe/Prague]")
        assertEquals(Duration.ofMinutes(30), NoticeSnooze.Evening.delay(now))
        assertEquals(Duration.ofHours(23), NoticeSnooze.Evening.delay(now.plusMinutes(30)))
        assertEquals(Duration.ofHours(1), NoticeSnooze.Hour.delay(now))
    }
}

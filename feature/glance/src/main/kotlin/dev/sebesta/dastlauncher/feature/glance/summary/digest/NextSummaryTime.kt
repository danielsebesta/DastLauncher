package dev.sebesta.dastlauncher.feature.glance.summary.digest

import dev.sebesta.dastlauncher.data.settings.SummaryTime
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

internal object NextSummaryTime {
    fun after(now: Instant, zone: ZoneId, times: List<SummaryTime>): Instant? {
        val today = now.atZone(zone).toLocalDate()
        return (0L until DAYS_SEARCHED).asSequence()
            .map { today.plusDays(it) }
            .flatMap { day -> times.asSequence().map { ZonedDateTime.of(day, it.toLocalTime(), zone).toInstant() } }
            .filter { it.isAfter(now) }
            .minOrNull()
    }

    private fun SummaryTime.toLocalTime(): LocalTime = LocalTime.of(hour, minute)

    private const val DAYS_SEARCHED = 3L
}

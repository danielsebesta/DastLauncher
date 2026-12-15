package dev.sebesta.dastlauncher.feature.glance.summary.digest

import dev.sebesta.dastlauncher.data.settings.SummaryTime
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

/** When the scheduled summary fires next. */
internal object NextSummaryTime {
    /**
     * The first moment after [now] that is one of [times] on a clock in [zone], or null when there are none.
     *
     * Three days are looked at, not one, because a zone change or a daylight-saving gap can move today's times past
     * midnight. A time the clock skips fires past the gap, where the clock's own rules put it (02:30 becomes 03:30 on
     * the night the clocks go forward); a time it repeats fires the first time it occurs.
     */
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

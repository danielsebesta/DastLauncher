package dev.sebesta.dastlauncher.feature.glance.summary.digest

import dev.sebesta.dastlauncher.data.settings.SummarySchedule
import java.time.Instant
import javax.inject.Inject

internal class SummaryScheduler @Inject constructor(
    private val alarms: SummaryAlarms,
    private val clock: SummaryClock,
) {
    fun arm(schedule: SummarySchedule): Instant? {
        val next = nextFire(schedule)
        if (next == null) alarms.cancel() else alarms.setAt(next.toEpochMilli())
        return next
    }

    fun nextFire(schedule: SummarySchedule): Instant? {
        if (!schedule.enabled) return null
        val now = clock.now()
        return NextSummaryTime.after(now.toInstant(), now.zone, schedule.times)
    }
}

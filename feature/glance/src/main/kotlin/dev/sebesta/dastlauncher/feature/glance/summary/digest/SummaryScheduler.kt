package dev.sebesta.dastlauncher.feature.glance.summary.digest

import dev.sebesta.dastlauncher.data.settings.SummarySchedule
import java.time.Instant
import javax.inject.Inject

/**
 * Keeps the one alarm in step with the stored schedule: armed for the next time while it is on, cancelled while it
 * is off. Arming is idempotent, so it may be called as often as convenient (process start, after each fire, after a
 * change of the schedule or of the clock).
 */
internal class SummaryScheduler @Inject constructor(
    private val alarms: SummaryAlarms,
    private val clock: SummaryClock,
) {
    /** Arms the next time of [schedule], or cancels the alarm when it is off; returns the time armed, if any. */
    fun arm(schedule: SummarySchedule): Instant? {
        val next = nextFire(schedule)
        if (next == null) alarms.cancel() else alarms.setAt(next.toEpochMilli())
        return next
    }

    /** The next time [schedule] would fire, without arming anything; null while it is off. */
    fun nextFire(schedule: SummarySchedule): Instant? {
        if (!schedule.enabled) return null
        val now = clock.now()
        return NextSummaryTime.after(now.toInstant(), now.zone, schedule.times)
    }
}

package dev.sebesta.dastlauncher.feature.glance

import javax.inject.Inject
import kotlin.time.Duration.Companion.hours

/** The next alarm while it is near enough to matter: an alarm a day away would hold the slot all day (spec 2.3). */
internal class NextAlarmSlotRule @Inject constructor(
    private val clock: GlanceClock,
    private val alarm: NextAlarmSource,
) : GlanceSlotRule {
    override fun slotAt(nowMillis: Long): GlanceSlot? {
        val trigger = alarm.triggerMillis() ?: return null
        if (trigger - nowMillis !in 0..SHOWN_LEAD.inWholeMilliseconds) return null
        return GlanceSlot.Alarm(clock.timeText(trigger))
    }

    private companion object {
        val SHOWN_LEAD = 12.hours
    }
}

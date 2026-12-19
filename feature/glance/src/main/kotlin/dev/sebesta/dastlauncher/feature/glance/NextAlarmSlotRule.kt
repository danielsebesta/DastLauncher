package dev.sebesta.dastlauncher.feature.glance

import javax.inject.Inject
import kotlin.time.Duration.Companion.hours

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

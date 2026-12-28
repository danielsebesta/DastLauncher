package dev.sebesta.dastlauncher.feature.glance

import javax.inject.Inject

internal class DeviceGlanceSlots @Inject constructor(
    private val rules: List<@JvmSuppressWildcards GlanceSlotRule>,
) : GlanceSlots {
    override fun slotAt(nowMillis: Long): GlanceSlot? =
        rules.filterNot { it is NextCalendarSlotRule }.firstNotNullOfOrNull { it.slotAt(nowMillis) }

    override fun eventAt(nowMillis: Long): GlanceSlot.CalendarEvent? =
        rules.filterIsInstance<NextCalendarSlotRule>().firstNotNullOfOrNull { it.slotAt(nowMillis) }
}

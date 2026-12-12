package dev.sebesta.dastlauncher.feature.glance.domain

import java.time.Instant

/** The one Line 3 item, or [Empty] when the line collapses. */
internal sealed interface AdaptiveSlot {
    data object Empty : AdaptiveSlot

    data object CalendarPermissionMissing : AdaptiveSlot

    data class Event(
        val occurrence: CalendarOccurrence,
        val prominence: EventProminence,
    ) : AdaptiveSlot

    data class Alarm(
        val triggerAt: Instant,
    ) : AdaptiveSlot

    data class Battery(
        val condition: BatteryCondition,
        val percent: Int,
    ) : AdaptiveSlot
}

package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.runtime.Immutable

@Immutable
sealed interface GlanceSlot {
    @Immutable
    data class CalendarEvent(
        val title: String,
        val timeText: String?,
        val beginMillis: Long,
        val endMillis: Long,
        val eventId: Long,
    ) : GlanceSlot {
        override fun toString(): String =
            "CalendarEvent(titleChars=${title.length}, timeText=$timeText, beginMillis=$beginMillis, " +
                "endMillis=$endMillis, eventId=$eventId)"
    }

    @Immutable
    data object CalendarPrompt : GlanceSlot

    @Immutable
    data class Alarm(val time: String) : GlanceSlot

    @Immutable
    data class Battery(val percent: Int, val kind: Kind) : GlanceSlot {
        enum class Kind { Charging, Low, Saver, Percent }
    }
}

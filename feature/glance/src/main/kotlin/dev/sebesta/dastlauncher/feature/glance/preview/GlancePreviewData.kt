package dev.sebesta.dastlauncher.feature.glance.preview

import dev.sebesta.dastlauncher.feature.glance.GlanceSlot
import dev.sebesta.dastlauncher.feature.glance.GlanceUiState

/** Sample states for the header's previews and screenshot tests. */
internal object GlancePreviewData {
    /** Nothing in the slot, so the third line collapses. */
    val idle = GlanceUiState(clock = "14:30", date = "Sat 12 Dec")

    val alarm = idle.copy(slot = GlanceSlot.Alarm(time = "07:00"))

    val nextEvent = idle.copy(
        slot = GlanceSlot.CalendarEvent(
            title = "Dentist",
            timeText = "16:30",
            beginMillis = 0L,
            endMillis = 0L,
            eventId = 0L,
        ),
    )

    val calendarPrompt = idle.copy(slot = GlanceSlot.CalendarPrompt)

    val doNotDisturb = alarm.copy(doNotDisturbOn = true)

    val charging = idle.copy(slot = GlanceSlot.Battery(percent = 68, kind = GlanceSlot.Battery.Kind.Charging))

    val lowBattery = idle.copy(slot = GlanceSlot.Battery(percent = 15, kind = GlanceSlot.Battery.Kind.Low))

    val batterySaver = idle.copy(slot = GlanceSlot.Battery(percent = 34, kind = GlanceSlot.Battery.Kind.Saver))

    /** A media card shows, so the header offers to hide it. */
    val mediaShown = idle.copy(mediaControlsAvailable = true, mediaControlsHidden = false)

    /** The user hid the media card from the header, so the header offers to show it again. */
    val mediaHidden = idle.copy(mediaControlsAvailable = true, mediaControlsHidden = true)
}

package dev.sebesta.dastlauncher.feature.glance

import javax.inject.Inject

/**
 * The header's way to ask for the calendar: a "Show next event" prompt in the slot line, last in the priority
 * order, so an alarm or a battery that asks for attention still wins. Shown only while next-event is on and the
 * permission is missing (glance spec rules 15 and 23–24).
 */
internal class CalendarPromptSlotRule @Inject constructor(
    private val access: CalendarAccess,
    private val preferences: GlancePreferences,
) : GlanceSlotRule {
    override fun slotAt(nowMillis: Long): GlanceSlot? =
        if (preferences.nextEvent && access.promptVisible) GlanceSlot.CalendarPrompt else null
}

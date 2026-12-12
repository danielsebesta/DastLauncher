package dev.sebesta.dastlauncher.feature.glance

import javax.inject.Inject

/**
 * The header's way to ask for the calendar: a "Show next event" prompt in the slot line, last in the priority
 * order, so an alarm or a battery that asks for attention still wins. Tapping it asks for `READ_CALENDAR` in place;
 * denying hides it, and granting replaces it with the next event.
 */
internal class CalendarPromptSlotRule @Inject constructor(
    private val access: CalendarAccess,
) : GlanceSlotRule {
    override fun slotAt(nowMillis: Long): GlanceSlot? =
        if (access.promptVisible) GlanceSlot.CalendarPrompt else null
}

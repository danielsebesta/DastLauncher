package dev.sebesta.dastlauncher.feature.glance

import javax.inject.Inject

internal class CalendarPromptSlotRule @Inject constructor(
    private val access: CalendarAccess,
    private val preferences: GlancePreferences,
) : GlanceSlotRule {
    override fun slotAt(nowMillis: Long): GlanceSlot? =
        if (preferences.nextEvent && access.promptVisible) GlanceSlot.CalendarPrompt else null
}

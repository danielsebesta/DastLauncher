package dev.sebesta.dastlauncher.feature.glance

/** The slot's answer, set by the test; [seenAt] records the moment the header asked. */
internal class FakeGlanceSlots(var slot: GlanceSlot? = null) : GlanceSlots {
    var seenAt: Long? = null

    override fun slotAt(nowMillis: Long): GlanceSlot? {
        seenAt = nowMillis
        return slot
    }
}

/** Records what the header asked the system to open. */
internal class FakeGlanceLauncher : GlanceLauncher {
    val opened = mutableListOf<String>()

    var calendarAt: Long? = null
    var slotOpened: GlanceSlot? = null

    override fun openClock() {
        opened += CLOCK
    }

    override fun openCalendar(nowMillis: Long) {
        opened += CALENDAR
        calendarAt = nowMillis
    }

    override fun openSlot(slot: GlanceSlot) {
        opened += SLOT
        slotOpened = slot
    }

    companion object {
        const val CLOCK = "clock"
        const val CALENDAR = "calendar"
        const val SLOT = "slot"
    }
}

/** The next alarm the rule reads, set by the test. */
internal class FakeNextAlarmSource(var trigger: Long? = null) : NextAlarmSource {
    override fun triggerMillis(): Long? = trigger
}

/** The battery the rule reads, set by the test. */
internal class FakeBatterySource(var snapshot: BatterySnapshot? = null) : BatterySource {
    override fun snapshot(): BatterySnapshot? = snapshot
}

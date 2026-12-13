package dev.sebesta.dastlauncher.feature.glance

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** The media card's visibility as the test sets it; [calls] records each hide and show. */
internal class FakeGlanceMediaVisibility(shown: Boolean = false) : GlanceMediaVisibility {
    private val shownState = MutableStateFlow(shown)

    override val isCardShown: Flow<Boolean> = shownState

    val calls = mutableListOf<String>()

    fun setShown(shown: Boolean) {
        shownState.value = shown
    }

    override fun hideCard() {
        calls += "hide"
    }

    override fun showCard() {
        calls += "show"
    }
}

/** Do Not Disturb as the test sets it; [on] starts the flow at the given state. */
internal class FakeDoNotDisturbSource(on: Boolean = false) : DoNotDisturbSource {
    private val state = MutableStateFlow(on)

    override val doNotDisturbOn: Flow<Boolean> = state

    fun setOn(on: Boolean) {
        state.value = on
    }
}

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

/** The calendar events the rule reads, set by the test; [queries] records each window it was asked for. */
internal class FakeNextCalendarSource(var events: List<CalendarEventSnapshot> = emptyList()) : NextCalendarSource {
    val queries = mutableListOf<Pair<Long, Long>>()

    override fun upcoming(fromMillis: Long, untilMillis: Long): List<CalendarEventSnapshot> {
        queries += fromMillis to untilMillis
        return events
    }
}

/** The calendar permission, set by the test; [refreshes] counts how often the header read it again. */
internal class FakeCalendarAccess(var grantedState: Boolean = false) : CalendarAccess {
    var refreshes: Int = 0
    var dismissed: Boolean = false

    override val granted: Boolean get() = grantedState

    override val promptVisible: Boolean get() = !grantedState && !dismissed

    override fun refresh() {
        refreshes += 1
    }

    override fun dismissPrompt() {
        dismissed = true
    }
}

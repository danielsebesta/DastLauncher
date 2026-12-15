package dev.sebesta.dastlauncher.feature.glance

import dev.sebesta.dastlauncher.feature.glance.domain.BatteryMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow

/** In-memory glance preferences for view-model and slot-rule tests. */
internal class FakeMutableGlancePreferences(
    nextEvent: Boolean = false,
    batteryMode: BatteryMode = BatteryMode.Smart,
    clockTapAction: GlanceTapAction = GlanceTapAction.ClockDefault,
    dateTapAction: GlanceTapAction = GlanceTapAction.DateDefault,
) : MutableGlancePreferences {
    private val state = MutableStateFlow(
        DefaultGlancePreferences(
            clockTapAction = clockTapAction,
            dateTapAction = dateTapAction,
            nextEvent = nextEvent,
            batteryMode = batteryMode,
        ),
    )

    override val changes: StateFlow<GlancePreferences> = state.asStateFlow()

    override val clockTapAction: GlanceTapAction get() = state.value.clockTapAction

    override val dateTapAction: GlanceTapAction get() = state.value.dateTapAction

    override val nextEvent: Boolean get() = state.value.nextEvent

    override val nextAlarm: Boolean get() = state.value.nextAlarm

    override val batteryMode: BatteryMode get() = state.value.batteryMode

    override val showRunningTimer: Boolean get() = state.value.showRunningTimer

    override val weather: Boolean get() = state.value.weather

    override val clockStyle: GlanceClockStyle get() = state.value.clockStyle

    override suspend fun setNextEvent(on: Boolean) {
        state.value = state.value.copy(nextEvent = on)
    }

    override suspend fun setNextAlarm(on: Boolean) {
        state.value = state.value.copy(nextAlarm = on)
    }

    override suspend fun setShowRunningTimer(on: Boolean) {
        state.value = state.value.copy(showRunningTimer = on)
    }

    override suspend fun setWeather(on: Boolean) {
        state.value = state.value.copy(weather = on)
    }

    override suspend fun setBatteryMode(mode: BatteryMode) {
        state.value = state.value.copy(batteryMode = mode)
    }

    override suspend fun setBatteryPercentage(on: Boolean) {
        setBatteryMode(if (on) BatteryMode.Always else BatteryMode.Smart)
    }

    override suspend fun setClockStyle(style: GlanceClockStyle) {
        state.value = state.value.copy(clockStyle = style)
    }

    override suspend fun setClockTapAction(action: GlanceTapAction) {
        state.value = state.value.copy(clockTapAction = action)
    }

    override suspend fun setDateTapAction(action: GlanceTapAction) {
        state.value = state.value.copy(dateTapAction = action)
    }
}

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

    val taps = mutableListOf<GlanceTapAction>()

    var tapAt: Long? = null
    var slotOpened: GlanceSlot? = null

    override fun openTap(action: GlanceTapAction, nowMillis: Long) {
        opened += TAP
        taps += action
        tapAt = nowMillis
    }

    override fun openSlot(slot: GlanceSlot) {
        opened += SLOT
        slotOpened = slot
    }

    companion object {
        const val TAP = "tap"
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

    override val changes: Flow<Unit> = emptyFlow()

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

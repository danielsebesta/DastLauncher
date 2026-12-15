package dev.sebesta.dastlauncher.feature.settings.fakes

import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.glance.GlancePreferences
import dev.sebesta.dastlauncher.feature.glance.GlanceTapAction
import dev.sebesta.dastlauncher.feature.glance.MutableGlancePreferences
import dev.sebesta.dastlauncher.feature.glance.domain.BatteryMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** The glance preferences in memory; every write updates the snapshot [changes] and the read properties. */
class FakeGlancePreferences(
    clockTapAction: GlanceTapAction = GlanceTapAction.ClockDefault,
    dateTapAction: GlanceTapAction = GlanceTapAction.DateDefault,
) : MutableGlancePreferences {
    private val state = MutableStateFlow(
        Snapshot(
            clockTapAction = clockTapAction,
            dateTapAction = dateTapAction,
        ),
    )

    override val changes: StateFlow<GlancePreferences> = state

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

    override suspend fun setBatteryPercentage(on: Boolean) {
        state.value = state.value.copy(batteryMode = if (on) BatteryMode.Always else BatteryMode.Smart)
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

    private data class Snapshot(
        override val clockTapAction: GlanceTapAction,
        override val dateTapAction: GlanceTapAction,
        override val nextEvent: Boolean = false,
        override val nextAlarm: Boolean = true,
        override val batteryMode: BatteryMode = BatteryMode.Smart,
        override val showRunningTimer: Boolean = true,
        override val weather: Boolean = false,
        override val clockStyle: GlanceClockStyle = GlanceClockStyle.Default,
    ) : GlancePreferences
}

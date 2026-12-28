package dev.sebesta.dastlauncher.feature.glance

import dev.sebesta.dastlauncher.core.common.DoNotDisturbSource
import dev.sebesta.dastlauncher.data.notifications.CompanionBatteries
import dev.sebesta.dastlauncher.data.notifications.CompanionBattery
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothDeviceOverride
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothDeviceSnapshot
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothGlancePreferences
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothGlanceSource
import dev.sebesta.dastlauncher.feature.glance.bluetooth.DefaultBluetoothGlancePreferences
import dev.sebesta.dastlauncher.feature.glance.bluetooth.MutableBluetoothGlancePreferences
import dev.sebesta.dastlauncher.feature.glance.domain.BatteryMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow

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

    override val dotMatrix: DotMatrixClockOptions get() = state.value.dotMatrix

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

    override suspend fun setDotMatrixOptions(options: DotMatrixClockOptions) {
        state.value = state.value.copy(dotMatrix = options.normalized())
    }

    override suspend fun setClockTapAction(action: GlanceTapAction) {
        state.value = state.value.copy(clockTapAction = action)
    }

    override suspend fun setDateTapAction(action: GlanceTapAction) {
        state.value = state.value.copy(dateTapAction = action)
    }
}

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

internal class FakeDoNotDisturbSource(on: Boolean = false) : DoNotDisturbSource {
    private val state = MutableStateFlow(on)

    override val doNotDisturbOn: Flow<Boolean> = state

    fun setOn(on: Boolean) {
        state.value = on
    }
}

internal class FakeGlanceSlots(var slot: GlanceSlot? = null) : GlanceSlots {
    var event: GlanceSlot.CalendarEvent? = null

    var seenAt: Long? = null

    override fun slotAt(nowMillis: Long): GlanceSlot? {
        seenAt = nowMillis
        return slot
    }

    override fun eventAt(nowMillis: Long): GlanceSlot.CalendarEvent? = event
}

internal class FakeGlanceLauncher : GlanceLauncher {
    val opened = mutableListOf<String>()

    val taps = mutableListOf<GlanceTapAction>()

    val fallbacks = mutableListOf<GlanceTapAction>()

    var tapAt: Long? = null
    var slotOpened: GlanceSlot? = null
    var stepsSource: String? = null

    override fun openTap(action: GlanceTapAction, fallback: GlanceTapAction, nowMillis: Long) {
        opened += TAP
        taps += action
        fallbacks += fallback
        tapAt = nowMillis
    }

    override fun openSlot(slot: GlanceSlot) {
        opened += SLOT
        slotOpened = slot
    }

    override fun openBattery() {
        opened += BATTERY
    }

    override fun openBluetooth() {
        opened += BLUETOOTH
    }

    override fun openOwnAppInfo() {
        opened += APP_INFO
    }

    var weatherPackage: String? = null

    override fun openWeather(packageName: String?) {
        opened += WEATHER
        weatherPackage = packageName
    }

    override fun openDoNotDisturb() {
        opened += DO_NOT_DISTURB
    }

    override fun openSteps(sourcePackage: String?) {
        opened += STEPS
        stepsSource = sourcePackage
    }

    override fun openStepsAccess() {
        opened += STEPS_ACCESS
    }

    companion object {
        const val TAP = "tap"
        const val SLOT = "slot"
        const val BATTERY = "battery"
        const val BLUETOOTH = "bluetooth"
        const val APP_INFO = "app info"
        const val DO_NOT_DISTURB = "do not disturb"
        const val STEPS = "steps"
        const val STEPS_ACCESS = "steps access"
        const val WEATHER = "weather"
    }
}

internal class FakeNextAlarmSource(var trigger: Long? = null) : NextAlarmSource {
    override fun triggerMillis(): Long? = trigger
}

internal class FakeBatterySource(var snapshot: BatterySnapshot? = null) : BatterySource {
    override fun snapshot(): BatterySnapshot? = snapshot
}

internal class FakeNextCalendarSource(var events: List<CalendarEventSnapshot> = emptyList()) : NextCalendarSource {
    val queries = mutableListOf<Pair<Long, Long>>()

    override val changes: Flow<Unit> = emptyFlow()

    override fun upcoming(fromMillis: Long, untilMillis: Long): List<CalendarEventSnapshot> {
        queries += fromMillis to untilMillis
        return events
    }
}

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

internal class FakeBluetoothGlanceSource(
    var granted: Boolean = true,
) : BluetoothGlanceSource {
    private val state = MutableStateFlow<Map<String, BluetoothDeviceSnapshot>>(emptyMap())

    override val devices: StateFlow<Map<String, BluetoothDeviceSnapshot>> = state

    var starts: Int = 0
    var stops: Int = 0

    fun setDevices(devices: List<BluetoothDeviceSnapshot>) {
        state.value = devices.associateBy { it.address }
    }

    override fun permissionGranted(): Boolean = granted

    override val adapterOn: StateFlow<Boolean> = MutableStateFlow(true)

    override fun start(owner: Any) {
        starts += 1
    }

    override fun stop(owner: Any) {
        stops += 1
    }
}

internal class FakeCompanionBatteries : CompanionBatteries {
    override val levels = MutableStateFlow<List<CompanionBattery>>(emptyList())
}

internal class FakeMutableBluetoothGlancePreferences(
    enabled: Boolean = false,
) : MutableBluetoothGlancePreferences {
    private val state = MutableStateFlow(DefaultBluetoothGlancePreferences(enabled = enabled))

    override val changes: StateFlow<BluetoothGlancePreferences> = state.asStateFlow()

    override val enabled: Boolean get() = state.value.enabled

    override val pinnedAddress: String? get() = state.value.pinnedAddress

    override val overrides: Map<String, BluetoothDeviceOverride> get() = state.value.overrides

    override suspend fun setEnabled(on: Boolean) {
        state.value = state.value.copy(enabled = on)
    }

    override suspend fun setPinnedAddress(address: String?) {
        state.value = state.value.copy(pinnedAddress = address)
    }

    override suspend fun setOverride(address: String, override: BluetoothDeviceOverride) {
        val cleaned = BluetoothDeviceOverride(
            alias = override.alias?.trim()?.takeIf { it.isNotEmpty() },
            icon = override.icon,
        )
        state.value = state.value.copy(
            overrides = if (cleaned.isEmpty) {
                state.value.overrides - address
            } else {
                state.value.overrides + (address to cleaned)
            },
        )
    }
}

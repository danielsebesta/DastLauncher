package dev.sebesta.dastlauncher.feature.glance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.common.DoNotDisturbSource
import dev.sebesta.dastlauncher.data.notifications.CompanionBatteries
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothGlanceSource
import dev.sebesta.dastlauncher.feature.glance.bluetooth.GlanceBluetooth
import dev.sebesta.dastlauncher.feature.glance.bluetooth.MutableBluetoothGlancePreferences
import dev.sebesta.dastlauncher.feature.glance.domain.BatteryMode
import dev.sebesta.dastlauncher.feature.glance.steps.GlanceSteps
import dev.sebesta.dastlauncher.feature.glance.steps.StepsPreferences
import dev.sebesta.dastlauncher.feature.glance.steps.StepsSource
import dev.sebesta.dastlauncher.feature.glance.weather.GlanceWeather
import dev.sebesta.dastlauncher.feature.glance.weather.WeatherPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class GlanceViewModel @Inject internal constructor(
    private val clock: GlanceClock,
    private val slots: GlanceSlots,
    private val launcher: GlanceLauncher,
    private val calendarAccess: CalendarAccess,
    private val doNotDisturb: DoNotDisturbSource,
    private val mediaVisibility: GlanceMediaVisibility,
    private val preferences: MutableGlancePreferences,
    private val nextCalendar: NextCalendarSource,
    private val battery: BatterySource,
    bluetoothSource: BluetoothGlanceSource,
    bluetoothPreferences: MutableBluetoothGlancePreferences,
    companionBatteries: CompanionBatteries,
    stepsSource: StepsSource,
    stepsPreferences: StepsPreferences,
    weatherPreferences: WeatherPreferences,
) : ViewModel() {
    @Volatile private var doNotDisturbOn = false

    @Volatile private var mediaCardShown = false

    @Volatile private var mediaHiddenByHeader = false

    private var menuOpen = false

    private val bluetooth = GlanceBluetooth(
        source = bluetoothSource,
        companions = companionBatteries,
        preferences = bluetoothPreferences,
        launcher = launcher,
        scope = viewModelScope,
        onChanged = { mutableState.value = read() },
    )

    private val steps = GlanceSteps(
        source = stepsSource,
        preferences = stepsPreferences,
        launcher = launcher,
        scope = viewModelScope,
        today = { Instant.ofEpochMilli(clock.nowMillis()).atZone(ZoneId.systemDefault()).toLocalDate() },
        onChanged = { mutableState.value = read() },
    )

    private val weather = GlanceWeather(
        preferences = weatherPreferences,
        glancePreferences = preferences,
        launcher = launcher,
        scope = viewModelScope,
        onChanged = { mutableState.value = read() },
    )

    private val mutableState = MutableStateFlow(read())

    val uiState: StateFlow<GlanceUiState> = mutableState.asStateFlow()

    private val clockWatch = GlanceClockWatch(viewModelScope, clock.changes) {
        steps.refresh()
        mutableState.value = read()
    }

    init {
        clockWatch.start()
        viewModelScope.launch {
            doNotDisturb.doNotDisturbOn.collect { on ->
                doNotDisturbOn = on
                mutableState.value = read()
            }
        }
        viewModelScope.launch {
            mediaVisibility.isCardShown.collect { shown ->
                mediaCardShown = shown
                if (shown) mediaHiddenByHeader = false
                mutableState.value = read()
            }
        }
        viewModelScope.launch {
            preferences.changes.collect { mutableState.value = read() }
        }
        viewModelScope.launch {
            nextCalendar.changes.collect { mutableState.value = read() }
        }
        bluetooth.watch()
        steps.watch()
        weather.watch()
    }

    fun onEvent(event: GlanceEvent) {
        when (event) {
            GlanceEvent.ClockTapped ->
                launcher.openTap(preferences.clockTapAction, GlanceTapAction.ClockDefault, clock.nowMillis())

            GlanceEvent.DateTapped ->
                launcher.openTap(preferences.dateTapAction, GlanceTapAction.DateDefault, clock.nowMillis())

            GlanceEvent.SlotTapped -> openSlot()

            GlanceEvent.EventTapped -> mutableState.value.event?.let(launcher::openSlot)

            GlanceEvent.BatteryTapped -> launcher.openBattery()

            GlanceEvent.BluetoothTapped -> launcher.openBluetooth()

            GlanceEvent.DoNotDisturbTapped -> launcher.openDoNotDisturb()

            GlanceEvent.MediaVisibilityToggled -> toggleMediaCard()

            GlanceEvent.HeaderLongPressed -> setMenuOpen(true)

            GlanceEvent.MenuDismissed -> setMenuOpen(false)

            else -> handleOtherEvent(event)
        }
    }

    private fun handleOtherEvent(event: GlanceEvent) {
        if (handlePreferenceEvent(event)) return
        if (bluetooth.handle(event) || steps.handle(event) || weather.handle(event)) return
        handleLifecycleEvent(event)
    }

    private fun handlePreferenceEvent(event: GlanceEvent): Boolean = when (event) {
        is GlanceEvent.NextEventChanged -> {
            viewModelScope.launch {
                preferences.setNextEvent(event.enabled)
                if (!event.enabled) calendarAccess.dismissPrompt()
            }
            if (event.enabled && !calendarAccess.granted) {
                mutableState.update { it.copy(calendarPermissionToAsk = true) }
            }
            true
        }

        is GlanceEvent.BatteryPercentageChanged -> {
            viewModelScope.launch { preferences.setBatteryPercentage(event.enabled) }
            true
        }

        is GlanceEvent.ClockStyleChanged -> {
            viewModelScope.launch { preferences.setClockStyle(event.style) }
            true
        }

        is GlanceEvent.CalendarPermissionAnswered -> {
            answerCalendarPermission(event.granted)
            true
        }

        else -> false
    }

    private fun handleLifecycleEvent(event: GlanceEvent) {
        when (event) {
            is GlanceEvent.DotMatrixOptionsChanged -> viewModelScope.launch {
                preferences.setDotMatrixOptions(event.options)
            }

            GlanceEvent.Resumed -> {
                clockWatch.start()
                calendarAccess.refresh()
                bluetooth.resume()
                steps.resume()
                weather.resume()
                mutableState.value = read()
            }

            GlanceEvent.Stopped -> {
                clockWatch.stop()
                bluetooth.pause()
                steps.pause()
            }

            else -> Unit
        }
    }

    override fun onCleared() = bluetooth.pause()

    private fun setMenuOpen(open: Boolean) {
        menuOpen = open
        mutableState.value = read()
    }

    private fun toggleMediaCard() {
        if (mediaHiddenByHeader && !mediaCardShown) {
            mediaVisibility.showCard()
            mediaHiddenByHeader = false
        } else if (mediaCardShown) {
            mediaVisibility.hideCard()
            mediaHiddenByHeader = true
        } else {
            return
        }
        mutableState.value = read()
    }

    private fun openSlot() {
        val slot = mutableState.value.slot ?: return
        if (slot == GlanceSlot.CalendarPrompt) {
            mutableState.update { it.copy(calendarPermissionToAsk = true) }
        } else {
            launcher.openSlot(slot)
        }
    }

    private fun answerCalendarPermission(granted: Boolean) {
        calendarAccess.refresh()
        if (!granted || !calendarAccess.granted) calendarAccess.dismissPrompt()
        mutableState.value = read()
    }

    private fun read(): GlanceUiState {
        val now = clock.nowMillis()
        val slot = slots.slotAt(now)
        return GlanceUiState(
            clock = clock.clockText(now),
            date = clock.dateText(now),
            slot = slot,
            event = slots.eventAt(now),
            doNotDisturbOn = doNotDisturbOn,
            mediaControlsAvailable = mediaCardShown || mediaHiddenByHeader,
            mediaControlsHidden = mediaHiddenByHeader && !mediaCardShown,
            menuOpen = menuOpen,
            nextEvent = preferences.nextEvent,
            batteryPercentage = preferences.batteryMode == BatteryMode.Always,
            batteryPercentOnDateLine = batteryPercentOnDateLine(slot),
            clockStyle = preferences.clockStyle,
            dotMatrix = preferences.dotMatrix,
            dateDots = if (
                preferences.clockStyle == GlanceClockStyle.DotMatrix && preferences.dotMatrix.showDate
            ) {
                clock.dateDotsText(now)
            } else {
                ""
            },
            clockTapAction = preferences.clockTapAction,
            dateTapAction = preferences.dateTapAction,
            bluetoothDevice = bluetooth.shownDevice(),
            bluetooth = bluetooth.sheetState(),
            bluetoothPermissionToAsk = bluetooth.permissionToAsk,
            bluetoothSheetOpen = bluetooth.sheetOpen,
            steps = steps.state,
            stepsPermissionToAsk = steps.permissionToAsk,
            weather = weather.settings.shownSnapshot(now),
            weatherUnit = weather.settings.unit,
            weatherSettings = weather.settings,
        )
    }

    private fun batteryPercentOnDateLine(slot: GlanceSlot?): Int? =
        if (preferences.batteryMode == BatteryMode.Always && slot !is GlanceSlot.Battery) {
            battery.snapshot()?.percent
        } else {
            null
        }
}

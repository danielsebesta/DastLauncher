package dev.sebesta.dastlauncher.feature.glance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.feature.glance.bluetooth.BluetoothGlanceSource
import dev.sebesta.dastlauncher.feature.glance.bluetooth.MutableBluetoothGlancePreferences
import dev.sebesta.dastlauncher.feature.glance.bluetooth.bluetoothGlanceDevice
import dev.sebesta.dastlauncher.feature.glance.bluetooth.bluetoothGlanceDevices
import dev.sebesta.dastlauncher.feature.glance.domain.BatteryMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * The one state the header shows and the taps it handles.
 *
 * It holds no timer of its own: the clock reports each minute and each change the system makes, and the state is read
 * again from it, so nothing drifts when the device is asleep. Tapping the calendar prompt does not ask for the
 * permission here, because only a screen can show the system dialog; it asks the screen instead, and takes the
 * answer back as [GlanceEvent.CalendarPermissionAnswered].
 */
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
    private val bluetooth: BluetoothGlanceSource,
    private val bluetoothPreferences: MutableBluetoothGlancePreferences,
) : ViewModel() {
    @Volatile private var doNotDisturbOn = false

    @Volatile private var mediaCardShown = false

    @Volatile private var mediaHiddenByHeader = false

    private var menuOpen = false

    private var bluetoothSheetOpen = false

    private var bluetoothPermissionToAsk = false

    private val mutableState = MutableStateFlow(read())

    val uiState: StateFlow<GlanceUiState> = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            clock.changes.collect { mutableState.value = read() }
        }
        viewModelScope.launch {
            doNotDisturb.doNotDisturbOn.collect { on ->
                doNotDisturbOn = on
                mutableState.value = read()
            }
        }
        viewModelScope.launch {
            mediaVisibility.isCardShown.collect { shown ->
                mediaCardShown = shown
                // A card that shows again (a new track after a hide) is shown, whatever hid it before.
                if (shown) mediaHiddenByHeader = false
                mutableState.value = read()
            }
        }
        viewModelScope.launch {
            preferences.changes.collect { mutableState.value = read() }
        }
        viewModelScope.launch {
            // Calendar answers are fetched off the main thread; each landed list can change the slot.
            nextCalendar.changes.collect { mutableState.value = read() }
        }
        viewModelScope.launch {
            bluetoothPreferences.changes.collect { preferences ->
                // The receiver is armed only while the row is on: off means no broadcasts are heard at all.
                if (preferences.enabled) bluetooth.start() else bluetooth.stop()
                mutableState.value = read()
            }
        }
        viewModelScope.launch {
            bluetooth.devices.collect { mutableState.value = read() }
        }
    }

    fun onEvent(event: GlanceEvent) {
        when (event) {
            GlanceEvent.ClockTapped -> launcher.openTap(preferences.clockTapAction, clock.nowMillis())
            GlanceEvent.DateTapped -> launcher.openTap(preferences.dateTapAction, clock.nowMillis())
            GlanceEvent.SlotTapped -> openSlot()
            GlanceEvent.MediaVisibilityToggled -> toggleMediaCard()
            GlanceEvent.HeaderLongPressed -> setMenuOpen(true)
            GlanceEvent.MenuDismissed -> setMenuOpen(false)
            else -> handleOtherEvent(event)
        }
    }

    private fun handleOtherEvent(event: GlanceEvent) {
        if (handlePreferenceEvent(event)) return
        if (handleBluetoothSettingsEvent(event)) return
        handleLifecycleEvent(event)
    }

    private fun handlePreferenceEvent(event: GlanceEvent): Boolean = when (event) {
        is GlanceEvent.NextEventChanged -> {
            viewModelScope.launch {
                preferences.setNextEvent(event.enabled)
                if (!event.enabled) calendarAccess.dismissPrompt()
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

    private fun handleBluetoothSettingsEvent(event: GlanceEvent): Boolean = when (event) {
        is GlanceEvent.BluetoothEnabledChanged -> {
            viewModelScope.launch {
                bluetoothPreferences.setEnabled(event.enabled)
                if (event.enabled && !bluetooth.permissionGranted()) {
                    bluetoothPermissionToAsk = true
                    mutableState.value = read()
                }
            }
            true
        }

        GlanceEvent.BluetoothSheetOpened, GlanceEvent.BluetoothSheetClosed -> {
            bluetoothSheetOpen = event == GlanceEvent.BluetoothSheetOpened
            mutableState.value = read()
            true
        }

        is GlanceEvent.BluetoothDevicePinned -> {
            viewModelScope.launch { bluetoothPreferences.setPinnedAddress(event.address) }
            true
        }

        is GlanceEvent.BluetoothOverrideSaved -> {
            viewModelScope.launch { bluetoothPreferences.setOverride(event.address, event.override) }
            true
        }

        else -> false
    }

    private fun handleLifecycleEvent(event: GlanceEvent) {
        when (event) {
            is GlanceEvent.BluetoothPermissionAnswered -> {
                bluetoothPermissionToAsk = false
                if (event.granted && bluetoothPreferences.enabled) bluetooth.start()
                mutableState.value = read()
            }

            is GlanceEvent.DotMatrixOptionsChanged -> viewModelScope.launch {
                preferences.setDotMatrixOptions(event.options)
            }

            GlanceEvent.Resumed -> {
                calendarAccess.refresh()
                // A grant made in system settings, or a device connected while away, lands on return.
                if (bluetoothPreferences.enabled) bluetooth.start()
                mutableState.value = read()
            }

            else -> Unit
        }
    }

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
            bluetoothDevice = bluetoothGlanceDevice(
                enabled = bluetoothPreferences.enabled,
                connected = bluetooth.devices.value.values,
                overrides = bluetoothPreferences.overrides,
                pinnedAddress = bluetoothPreferences.pinnedAddress,
            ),
            bluetoothDevices = bluetoothGlanceDevices(
                connected = bluetooth.devices.value.values,
                overrides = bluetoothPreferences.overrides,
                pinnedAddress = bluetoothPreferences.pinnedAddress,
            ),
            bluetoothEnabled = bluetoothPreferences.enabled,
            bluetoothPinnedAddress = bluetoothPreferences.pinnedAddress,
            bluetoothPermissionGranted = bluetooth.permissionGranted(),
            bluetoothPermissionToAsk = bluetoothPermissionToAsk,
            bluetoothSheetOpen = bluetoothSheetOpen,
        )
    }

    /** With "always show" on, the percent joins the date when another item holds the slot, so it is never hidden. */
    private fun batteryPercentOnDateLine(slot: GlanceSlot?): Int? =
        if (preferences.batteryMode == BatteryMode.Always && slot !is GlanceSlot.Battery) {
            battery.snapshot()?.percent
        } else {
            null
        }
}

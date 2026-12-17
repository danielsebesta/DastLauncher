package dev.sebesta.dastlauncher.feature.glance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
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
) : ViewModel() {
    @Volatile private var doNotDisturbOn = false

    @Volatile private var mediaCardShown = false

    @Volatile private var mediaHiddenByHeader = false

    private var menuOpen = false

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
    }

    fun onEvent(event: GlanceEvent) {
        when (event) {
            GlanceEvent.ClockTapped -> launcher.openTap(preferences.clockTapAction, clock.nowMillis())

            GlanceEvent.DateTapped -> launcher.openTap(preferences.dateTapAction, clock.nowMillis())

            GlanceEvent.SlotTapped -> openSlot()

            GlanceEvent.MediaVisibilityToggled -> toggleMediaCard()

            GlanceEvent.HeaderLongPressed -> {
                menuOpen = true
                mutableState.value = read()
            }

            GlanceEvent.MenuDismissed -> {
                menuOpen = false
                mutableState.value = read()
            }

            is GlanceEvent.NextEventChanged -> viewModelScope.launch {
                preferences.setNextEvent(event.enabled)
                if (!event.enabled) calendarAccess.dismissPrompt()
            }

            is GlanceEvent.BatteryPercentageChanged -> viewModelScope.launch {
                preferences.setBatteryPercentage(event.enabled)
            }

            is GlanceEvent.ClockStyleChanged -> viewModelScope.launch {
                preferences.setClockStyle(event.style)
            }

            is GlanceEvent.CalendarPermissionAnswered -> answerCalendarPermission(event.granted)

            GlanceEvent.Resumed -> {
                calendarAccess.refresh()
                mutableState.value = read()
            }
        }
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
            clockTapAction = preferences.clockTapAction,
            dateTapAction = preferences.dateTapAction,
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

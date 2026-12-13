package dev.sebesta.dastlauncher.feature.glance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
) : ViewModel() {
    @Volatile private var doNotDisturbOn = false

    @Volatile private var mediaCardShown = false

    @Volatile private var mediaHiddenByHeader = false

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
    }

    fun onEvent(event: GlanceEvent) {
        when (event) {
            GlanceEvent.ClockTapped -> launcher.openClock()

            GlanceEvent.DateTapped -> launcher.openCalendar(clock.nowMillis())

            GlanceEvent.SlotTapped -> openSlot()

            GlanceEvent.MediaVisibilityToggled -> toggleMediaCard()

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
            mutableState.value = mutableState.value.copy(calendarPermissionToAsk = true)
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
        return GlanceUiState(
            clock = clock.clockText(now),
            date = clock.dateText(now),
            slot = slots.slotAt(now),
            doNotDisturbOn = doNotDisturbOn,
            mediaControlsAvailable = mediaCardShown || mediaHiddenByHeader,
            mediaControlsHidden = mediaHiddenByHeader && !mediaCardShown,
        )
    }
}

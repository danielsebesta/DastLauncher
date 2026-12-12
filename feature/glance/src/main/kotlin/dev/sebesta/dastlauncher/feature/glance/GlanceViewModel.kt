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
 * The one state the header shows and the three taps it handles.
 *
 * It holds no timer of its own: the clock reports each minute and each change the system makes, and the state is read
 * again from it, so nothing drifts when the device is asleep.
 */
@HiltViewModel
class GlanceViewModel @Inject internal constructor(
    private val clock: GlanceClock,
    private val slots: GlanceSlots,
    private val launcher: GlanceLauncher,
) : ViewModel() {
    private val mutableState = MutableStateFlow(read())

    val uiState: StateFlow<GlanceUiState> = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            clock.changes.collect { mutableState.value = read() }
        }
    }

    fun onEvent(event: GlanceEvent) {
        when (event) {
            GlanceEvent.ClockTapped -> launcher.openClock()
            GlanceEvent.DateTapped -> launcher.openCalendar(clock.nowMillis())
            GlanceEvent.SlotTapped -> mutableState.value.slot?.let(launcher::openSlot)
        }
    }

    private fun read(): GlanceUiState {
        val now = clock.nowMillis()
        return GlanceUiState(
            clock = clock.clockText(now),
            date = clock.dateText(now),
            slot = slots.slotAt(now),
        )
    }
}

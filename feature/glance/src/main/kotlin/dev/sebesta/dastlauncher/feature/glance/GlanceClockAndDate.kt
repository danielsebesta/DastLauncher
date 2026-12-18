package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun glanceClockAndDate(
    state: GlanceUiState,
    onEvent: (GlanceEvent) -> Unit,
    onLongPress: () -> Unit,
    clockReplacement: (@Composable () -> Unit)?,
    dotMatrixSecondOverride: Int?,
): Boolean {
    if (clockReplacement != null) {
        ClockReplacementBox(onLongPress = onLongPress) { clockReplacement() }
    } else if (state.clockStyle != GlanceClockStyle.Default) {
        StyledClock(
            clock = state.clock,
            style = state.clockStyle,
            action = state.clockTapAction,
            onClick = { onEvent(GlanceEvent.ClockTapped) },
            onLongClick = onLongPress,
            dotMatrix = state.dotMatrix,
            dateDots = state.dateDots,
            date = state.date,
            dotMatrixSecondOverride = dotMatrixSecondOverride,
        )
    } else {
        Clock(state.clock, state.clockTapAction, { onEvent(GlanceEvent.ClockTapped) }, onLongPress)
    }
    val dateText = state.batteryPercentOnDateLine?.let {
        stringResource(R.string.glance_date_with_battery, state.date, it)
    } ?: state.date
    val dotDateShown = state.clockStyle == GlanceClockStyle.DotMatrix &&
        state.dotMatrix.showDate &&
        state.dateDots.isNotEmpty() &&
        state.batteryPercentOnDateLine == null
    val inlineBatterySlot = if (state.clockStyle.stacked) state.slot as? GlanceSlot.Battery else null
    val inlineBattery = inlineBatterySlot != null
    if (inlineBatterySlot != null) {
        GlanceDateAndBattery(state, inlineBatterySlot, dateText, onEvent, onLongPress)
    } else if (!dotDateShown) {
        Date(
            date = dateText,
            action = state.dateTapAction,
            onClick = { onEvent(GlanceEvent.DateTapped) },
            onLongClick = onLongPress,
        )
    }
    return inlineBattery
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GlanceDateAndBattery(
    state: GlanceUiState,
    batterySlot: GlanceSlot.Battery,
    dateText: String,
    onEvent: (GlanceEvent) -> Unit,
    onLongPress: () -> Unit,
) {
    FlowRow(itemVerticalAlignment = Alignment.CenterVertically) {
        Date(
            date = dateText,
            action = state.dateTapAction,
            onClick = { onEvent(GlanceEvent.DateTapped) },
            onLongClick = onLongPress,
        )
        SlotItem(
            slot = batterySlot,
            doNotDisturbOn = false,
            onClick = { onEvent(GlanceEvent.SlotTapped) },
            onLongClick = onLongPress,
        )
    }
}

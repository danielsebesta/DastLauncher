package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.feature.glance.steps.StepsItem

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun GlanceClockAndDate(
    state: GlanceUiState,
    onEvent: (GlanceEvent) -> Unit,
    onLongPress: () -> Unit,
    clockReplacement: (@Composable () -> Unit)?,
    dotMatrixSecondOverride: Int?,
) {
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
    val inlineBatterySlot = state.batteryBesideDate
    GlanceDateLine(
        state = state,
        dateText = dateText.takeUnless { dotDateShown && inlineBatterySlot == null },
        batterySlot = inlineBatterySlot,
        onEvent = onEvent,
        onLongPress = onLongPress,
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GlanceDateLine(
    state: GlanceUiState,
    dateText: String?,
    batterySlot: GlanceSlot.Battery?,
    onEvent: (GlanceEvent) -> Unit,
    onLongPress: () -> Unit,
) {
    FlowRow(itemVerticalAlignment = Alignment.CenterVertically) {
        if (dateText != null) {
            Date(
                date = dateText,
                action = state.dateTapAction,
                onClick = { onEvent(GlanceEvent.DateTapped) },
                onLongClick = onLongPress,
            )
        }
        if (batterySlot != null) {
            SlotItem(
                slot = batterySlot,
                doNotDisturbOn = false,
                onClick = { onEvent(GlanceEvent.SlotTapped) },
                onLongClick = onLongPress,
            )
        }
        StepsItem(
            count = state.steps.count,
            onClick = { onEvent(GlanceEvent.StepsTapped) },
            onLongClick = onLongPress,
        )
    }
}

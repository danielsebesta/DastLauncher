package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.feature.glance.clock.DotMatrixDate
import dev.sebesta.dastlauncher.feature.glance.clock.wallpaperInk
import dev.sebesta.dastlauncher.feature.glance.steps.StepsItem
import java.text.NumberFormat

private const val PERCENT = 100.0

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
            dotMatrixSecondOverride = dotMatrixSecondOverride,
        )
    } else {
        DefaultClock(state.clock, state.clockTapAction, { onEvent(GlanceEvent.ClockTapped) }, onLongPress)
    }
    FlowRow(itemVerticalAlignment = Alignment.CenterVertically) {
        DateItem(
            state = state,
            inDots = clockReplacement == null && state.dateInDots,
            tap = glanceTap(tapActionLabel(state.dateTapAction), { onEvent(GlanceEvent.DateTapped) }, onLongPress),
        )
        state.batteryPercentOnDateLine?.let { percent ->
            BatteryPercentItem(percent, { onEvent(GlanceEvent.BatteryTapped) }, onLongPress)
        }
        state.batteryBesideDate?.let { battery ->
            SlotItem(battery, { onEvent(GlanceEvent.SlotTapped) }, onLongPress)
        }
        StepsItem(
            count = state.steps.count,
            onClick = { onEvent(GlanceEvent.StepsTapped) },
            onLongClick = onLongPress,
        )
    }
}

@Composable
private fun DateItem(state: GlanceUiState, inDots: Boolean, tap: GlanceTap) {
    if (inDots) {
        GlanceItem(tap = tap, description = state.date) {
            DotMatrixDate(state.dateDots, wallpaperInk(), state.dotMatrix)
        }
    } else {
        GlanceItem(text = state.date, tap = tap, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun BatteryPercentItem(percent: Int, onClick: () -> Unit, onLongClick: () -> Unit) {
    val locale = LocalLocale.current.platformLocale
    val text = remember(percent, locale) { NumberFormat.getPercentInstance(locale).format(percent / PERCENT) }
    GlanceItem(
        text = text,
        tap = glanceTap(stringResource(R.string.glance_action_open_battery), onClick, onLongClick),
        icon = painterResource(batteryIcon(percent)),
        description = stringResource(R.string.glance_slot_battery_percent, percent),
    )
}

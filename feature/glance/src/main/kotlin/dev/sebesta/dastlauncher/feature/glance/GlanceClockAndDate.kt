package dev.sebesta.dastlauncher.feature.glance

import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import dev.sebesta.dastlauncher.feature.glance.clock.DotMatrixDate
import dev.sebesta.dastlauncher.feature.glance.clock.wallpaperInk
import dev.sebesta.dastlauncher.feature.glance.steps.StepsItem
import dev.sebesta.dastlauncher.feature.glance.weather.WeatherItem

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
        if (state.doNotDisturbOn) {
            DoNotDisturbItem({ onEvent(GlanceEvent.DoNotDisturbTapped) }, onLongPress)
        }
        state.batteryPercentOnDateLine?.let { percent ->
            BatteryPercentItem(percent, { onEvent(GlanceEvent.BatteryTapped) }, onLongPress)
        }
        state.batteryBesideDate?.let { battery ->
            SlotItem(battery, { onEvent(GlanceEvent.SlotTapped) }, onLongPress)
        }
        state.weather?.let { weather ->
            WeatherItem(weather, state.weatherUnit, { onEvent(GlanceEvent.WeatherTapped) }, onLongPress)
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
            DotMatrixDate(
                text = state.dateDots,
                ink = wallpaperInk(),
                options = state.dotMatrix,
                modifier = Modifier.align(Alignment.CenterVertically),
            )
        }
    } else {
        GlanceItem(text = state.date, tap = tap, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun BatteryPercentItem(percent: Int, onClick: () -> Unit, onLongClick: () -> Unit) {
    GlanceItem(
        text = percentText(percent),
        tap = glanceTap(stringResource(R.string.glance_action_open_battery), onClick, onLongClick),
        icon = painterResource(batteryIcon(percent)),
        description = stringResource(R.string.glance_slot_battery_percent, percent),
    )
}

@Composable
private fun DoNotDisturbItem(onClick: () -> Unit, onLongClick: () -> Unit) {
    GlanceItem(
        tap = glanceTap(stringResource(R.string.glance_action_open_do_not_disturb), onClick, onLongClick),
        icon = rememberVectorPainter(Icons.Outlined.DarkMode),
        description = stringResource(R.string.glance_do_not_disturb_on),
    )
}

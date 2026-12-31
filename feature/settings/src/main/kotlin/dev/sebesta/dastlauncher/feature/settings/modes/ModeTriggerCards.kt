package dev.sebesta.dastlauncher.feature.settings.modes

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.DastTimePickerDialog
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsValueRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeSchedule
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsCardGroup
import java.time.format.TextStyle

@Composable
internal fun ModeTriggerCards(draft: LauncherMode, onDraftChange: (LauncherMode) -> Unit) {
    val schedule = draft.schedule
    val onScheduleChange = { next: ModeSchedule? -> onDraftChange(draft.copy(schedule = next)) }
    var picking by rememberSaveable { mutableStateOf<ScheduleEdge?>(null) }
    SettingsCardGroup {
        setting(SearchableSetting.ModeSchedule) {
            SettingsSwitchRow(
                title = stringResource(R.string.settings_mode_schedule_switch),
                checked = schedule != null,
                onCheckedChange = { on -> onScheduleChange(if (on) WEEKDAY_OFFICE_HOURS else null) },
            )
        }
        if (schedule != null) {
            unindexed {
                ScheduleDays(
                    days = schedule.days,
                    onDaysChange = { days ->
                        onScheduleChange(if (days.isEmpty()) null else schedule.copy(days = days))
                    },
                )
            }
            unindexed {
                SettingsValueRow(
                    title = stringResource(R.string.settings_mode_schedule_start),
                    value = formatMinute(schedule.startMinute),
                    onClick = { picking = ScheduleEdge.Start },
                )
            }
            unindexed {
                SettingsValueRow(
                    title = stringResource(R.string.settings_mode_schedule_end),
                    value = endValue(schedule),
                    onClick = { picking = ScheduleEdge.End },
                )
            }
        }
        setting(SearchableSetting.ModeDoNotDisturb) {
            SettingsSwitchRow(
                title = stringResource(R.string.settings_mode_dnd_switch),
                checked = draft.followsDoNotDisturb,
                onCheckedChange = { onDraftChange(draft.copy(followsDoNotDisturb = it)) },
            )
        }
    }
    val edge = picking
    if (schedule != null && edge != null) {
        ScheduleTimePicker(
            schedule = schedule,
            edge = edge,
            onPick = {
                onScheduleChange(it)
                picking = null
            },
            onDismiss = { picking = null },
        )
    }
}

@Composable
private fun ScheduleTimePicker(
    schedule: ModeSchedule,
    edge: ScheduleEdge,
    onPick: (ModeSchedule) -> Unit,
    onDismiss: () -> Unit,
) {
    val minute = if (edge == ScheduleEdge.Start) schedule.startMinute else schedule.endMinute
    DastTimePickerDialog(
        initialHour = minute / MINUTES_PER_HOUR,
        initialMinute = minute % MINUTES_PER_HOUR,
        onDismissRequest = onDismiss,
        onConfirm = { hour, pickedMinute ->
            val picked = hour * MINUTES_PER_HOUR + pickedMinute
            onPick(
                if (edge == ScheduleEdge.Start) {
                    schedule.copy(startMinute = picked)
                } else {
                    schedule.copy(endMinute = picked)
                },
            )
        },
        confirmLabel = stringResource(R.string.settings_mode_save),
        dismissLabel = stringResource(android.R.string.cancel),
        is24Hour = DateFormat.is24HourFormat(LocalContext.current),
    )
}

@Composable
private fun endValue(schedule: ModeSchedule): String {
    val end = formatMinute(schedule.endMinute)
    return if (schedule.endMinute <= schedule.startMinute) {
        stringResource(R.string.settings_mode_schedule_end_next_day, end)
    } else {
        end
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScheduleDays(days: Set<Int>, onDaysChange: (Set<Int>) -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Small),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        localeDayOrder().forEach { day ->
            val fullName = day.getDisplayName(TextStyle.FULL_STANDALONE, locale)
            FilterChip(
                selected = day.value in days,
                onClick = { onDaysChange(if (day.value in days) days - day.value else days + day.value) },
                label = {
                    Text(
                        text = day.getDisplayName(TextStyle.SHORT_STANDALONE, locale),
                        modifier = Modifier.clearAndSetSemantics { contentDescription = fullName },
                    )
                },
            )
        }
    }
}

private enum class ScheduleEdge { Start, End }

private val WEEKDAY_OFFICE_HOURS = ModeSchedule(
    days = setOf(1, 2, 3, 4, 5),
    startMinute = 9 * MINUTES_PER_HOUR,
    endMinute = 17 * MINUTES_PER_HOUR,
)

@Preview(widthDp = 360)
@Composable
private fun ModeTriggerCardsPreview() {
    DastLauncherTheme {
        ModeTriggerCards(
            draft = LauncherMode(
                id = "work",
                name = "Work",
                schedule = WEEKDAY_OFFICE_HOURS,
                followsDoNotDisturb = true,
            ),
            onDraftChange = {},
        )
    }
}

package dev.sebesta.dastlauncher.feature.glance.summary.digest

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.component.items
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.data.settings.SummarySchedule
import dev.sebesta.dastlauncher.data.settings.SummaryTime
import dev.sebesta.dastlauncher.feature.glance.R

@Composable
fun SummaryTimesGroup(
    schedule: SummarySchedule,
    onChange: (SummarySchedule) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
) {
    var editing by rememberSaveable(stateSaver = SummaryTimeSaver) { mutableStateOf<SummaryTime?>(null) }
    var adding by rememberSaveable { mutableStateOf(false) }
    SegmentedCardGroup(modifier = modifier, containerColor = containerColor) {
        items(schedule.times) { time ->
            val label = rememberSummaryTimeLabel(time)
            SettingsNavigationRow(
                title = label,
                onClick = { editing = time },
                enabled = enabled,
                trailingContent = if (schedule.times.size > 1) {
                    {
                        IconButton(onClick = { onChange(schedule.withoutTime(time)) }, enabled = enabled) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = stringResource(R.string.glance_schedule_remove_time, label),
                            )
                        }
                    }
                } else {
                    null
                },
            )
        }
        if (schedule.canAddTime) {
            item {
                SettingsNavigationRow(
                    title = stringResource(R.string.glance_schedule_add_time),
                    onClick = { adding = true },
                    icon = rememberVectorPainter(Icons.Outlined.Add),
                    enabled = enabled,
                )
            }
        }
    }
    editing?.let { old ->
        SummaryTimePickerDialog(
            initial = old,
            onConfirm = { picked ->
                onChange(schedule.withTimeReplaced(old, picked))
                editing = null
            },
            onDismiss = { editing = null },
        )
    }
    if (adding) {
        SummaryTimePickerDialog(
            initial = schedule.times.last(),
            onConfirm = { picked ->
                onChange(schedule.withTime(picked))
                adding = false
            },
            onDismiss = { adding = false },
        )
    }
}

private val SummaryTimeSaver = Saver<SummaryTime?, String>(
    save = { time -> time?.format() },
    restore = SummaryTime::parse,
)

@Preview(widthDp = 360)
@Composable
private fun SummaryTimesGroupPreview() {
    DastLauncherTheme { SummaryTimesGroup(schedule = SummarySchedule(enabled = true), onChange = {}) }
}

@Preview(widthDp = 360)
@Composable
private fun SummaryTimesGroupFullPreview() {
    DastLauncherTheme {
        SummaryTimesGroup(schedule = SummarySchedule(enabled = true, times = PREVIEW_TIMES), onChange = {})
    }
}

private val PREVIEW_TIMES = listOf(
    SummaryTime(7, 0),
    SummaryTime(12, 0),
    SummaryTime(16, 30),
    SummaryTime(21, 0),
)

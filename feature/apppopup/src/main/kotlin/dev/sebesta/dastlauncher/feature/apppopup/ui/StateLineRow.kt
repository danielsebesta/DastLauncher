package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.logic.StateLine

@Composable
internal fun StateLineRow(
    line: StateLine,
    onEvent: (AppPopupEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val message = when (line) {
        StateLine.WorkPaused -> stringResource(R.string.apppopup_work_paused)

        is StateLine.Suspended -> line.reason?.let { stringResource(R.string.apppopup_paused_by, it) }
            ?: stringResource(R.string.apppopup_app_paused)

        StateLine.Archived -> stringResource(R.string.apppopup_archived_line)
    }
    val button = when (line) {
        StateLine.WorkPaused -> stringResource(R.string.apppopup_turn_on)
        is StateLine.Suspended -> stringResource(R.string.apppopup_open)
        StateLine.Archived -> stringResource(R.string.apppopup_restore)
    }
    val icon = when (line) {
        StateLine.WorkPaused -> Icons.Filled.Pause
        is StateLine.Suspended -> Icons.Filled.HourglassEmpty
        StateLine.Archived -> Icons.Filled.Archive
    }
    FlowRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Small),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
        Text(text = message, style = MaterialTheme.typography.bodyLarge)
        Button(
            onClick = { onEvent(line.event()) },
            modifier = Modifier.heightIn(min = Sizes.MinTouchTarget),
        ) {
            Text(text = button)
        }
    }
}

private fun StateLine.event(): AppPopupEvent = when (this) {
    StateLine.WorkPaused -> AppPopupEvent.TurnOnWork
    is StateLine.Suspended -> AppPopupEvent.OpenSuspended
    StateLine.Archived -> AppPopupEvent.RestoreArchived
}

@Preview
@Composable
private fun StateLineRowPreview() {
    DastLauncherTheme {
        Column {
            StateLineRow(line = StateLine.WorkPaused, onEvent = {})
            StateLineRow(line = StateLine.Suspended(reason = null), onEvent = {})
            StateLineRow(line = StateLine.Archived, onEvent = {})
        }
    }
}

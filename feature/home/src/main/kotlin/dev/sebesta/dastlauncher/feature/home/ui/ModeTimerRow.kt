package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SegmentedCardGroup
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.ui.modes.ModeRowIcon
import dev.sebesta.dastlauncher.feature.home.ModeOption
import dev.sebesta.dastlauncher.feature.home.R
import java.time.Duration

@Composable
internal fun ModeTimerRow(modes: List<ModeOption>, onStart: (String, Duration) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    val title = stringResource(R.string.home_mode_timer)
    SegmentedCardGroup {
        item {
            SettingsNavigationRow(
                title = title,
                onClick = { open = true },
                leadingContent = { ModeRowIcon(Icons.Outlined.Timer) },
            )
        }
    }
    if (!open) return
    val choice = modes.firstOrNull { it.id == selected }
    val close = {
        open = false
        selected = null
    }
    AlertDialog(
        title = { Text(choice?.name ?: title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (choice == null) {
                    modes.forEach { mode -> SettingsNavigationRow(mode.name, onClick = { selected = mode.id }) }
                } else {
                    SettingsNavigationRow(stringResource(R.string.home_mode_one_hour), onClick = {
                        close()
                        onStart(choice.id, Duration.ofHours(1))
                    })
                    SettingsNavigationRow(stringResource(R.string.home_mode_two_hours), onClick = {
                        close()
                        onStart(choice.id, Duration.ofHours(2))
                    })
                }
            }
        },
        onDismissRequest = close,
        confirmButton = { TextButton(onClick = close) { Text(stringResource(android.R.string.cancel)) } },
    )
}

@Preview
@Composable
private fun ModeTimerRowPreview() {
    DastLauncherTheme { ModeTimerRow(listOf(ModeOption("focus", "Focus"))) { _, _ -> } }
}

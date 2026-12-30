package dev.sebesta.dastlauncher.feature.settings.ui.gesturedemo

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsCardGroup
import dev.sebesta.dastlauncher.core.ui.R as UiR

@Composable
internal fun GestureDemoRow(entry: SearchableSetting, content: @Composable () -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    val title = stringResource(entry.title)
    SettingsCardGroup {
        setting(entry) {
            SettingsNavigationRow(title = title, onClick = { open = true }, showChevron = true)
        }
    }
    if (open) {
        AlertDialog(
            onDismissRequest = { open = false },
            title = { Text(title) },
            text = { Column(Modifier.verticalScroll(rememberScrollState())) { content() } },
            confirmButton = {
                TextButton(onClick = { open = false }) { Text(stringResource(UiR.string.ui_rules_close)) }
            },
        )
    }
}

@Preview
@Composable
private fun GestureDemoRowPreview() {
    DastLauncherTheme {
        GestureDemoRow(SearchableSetting.GestureDemo) { Text(stringResource(R.string.settings_gesture_demo_hint)) }
    }
}

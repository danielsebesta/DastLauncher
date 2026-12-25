package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.ListItem
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme

@Composable
fun SettingsRadioRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
    enabled: Boolean = true,
    highlighted: Boolean = false,
    leadingContent: (@Composable () -> Unit)? = null,
) {
    ListItem(
        onClick = onClick,
        modifier = modifier.semantics {
            role = Role.RadioButton
            this.selected = selected
        },
        enabled = enabled,
        leadingContent = leadingContent,
        trailingContent = { RadioButton(selected = selected, onClick = null, enabled = enabled) },
        supportingContent = summary?.let { { Text(text = it) } },
        verticalAlignment = Alignment.CenterVertically,
        colors = if (highlighted) highlightedListItemColors() else calmListItemColors(),
        shapes = calmListItemShapes(),
    ) {
        Text(text = title)
    }
}

@Preview(widthDp = 360)
@Composable
private fun SettingsRadioRowPreview() {
    DastLauncherTheme {
        Column {
            SettingsRadioRow(title = "Automatic", summary = "Schedule and NFC decide", selected = true, onClick = {})
            SettingsRadioRow(title = "Work", summary = "Active, schedule", selected = false, onClick = {})
        }
    }
}

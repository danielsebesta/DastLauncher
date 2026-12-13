package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme

/** A fact the user can read but not change or open, such as a version. It is one focus stop reading title and value. */
@Composable
fun SettingsInfoRow(title: String, value: String, modifier: Modifier = Modifier) {
    ListItem(
        modifier = modifier,
        supportingContent = { Text(text = value) },
        colors = calmListItemColors(),
    ) {
        Text(text = title)
    }
}

@Preview(widthDp = 360)
@Composable
private fun SettingsInfoRowPreview() {
    DastLauncherTheme {
        SettingsInfoRow(title = "Version", value = "0.1.0")
    }
}

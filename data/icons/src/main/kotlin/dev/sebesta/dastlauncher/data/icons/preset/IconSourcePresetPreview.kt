package dev.sebesta.dastlauncher.data.icons.preset

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme

@Preview(showBackground = true)
@Composable
private fun IconSourcePresetLabelsPreview() {
    DastLauncherTheme {
        Column {
            IconSourcePreset.catalog.forEach { preset ->
                Text(text = stringResource(preset.labelRes))
            }
        }
    }
}

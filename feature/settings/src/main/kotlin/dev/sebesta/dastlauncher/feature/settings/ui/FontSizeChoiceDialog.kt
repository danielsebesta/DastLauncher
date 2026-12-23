package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.FontSize
import dev.sebesta.dastlauncher.feature.settings.R

@Composable
internal fun FontSizeChoiceDialog(selected: FontSize, onSelect: (FontSize) -> Unit, onDismiss: () -> Unit) {
    SettingsChoiceDialog(
        title = stringResource(R.string.settings_font_size_title),
        choices = FontSize.entries.map { SettingsChoice(it, stringResource(it.label())) },
        selected = selected,
        onSelect = onSelect,
        onDismiss = onDismiss,
    )
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun FontSizeChoiceDialogPreview() {
    DastLauncherTheme { FontSizeChoiceDialog(selected = FontSize.Default, onSelect = {}, onDismiss = {}) }
}

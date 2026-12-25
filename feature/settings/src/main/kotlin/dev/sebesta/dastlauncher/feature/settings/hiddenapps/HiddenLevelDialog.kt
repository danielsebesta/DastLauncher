package dev.sebesta.dastlauncher.feature.settings.hiddenapps

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsChoice
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsChoiceDialog

@Composable
internal fun HiddenLevelDialog(item: HiddenAppItem, onSelect: (HiddenLevel) -> Unit, onDismiss: () -> Unit) {
    SettingsChoiceDialog(
        title = item.label,
        choices = listOf(
            SettingsChoice(HiddenLevel.Shown, stringResource(R.string.settings_hidden_apps_choice_shown)),
            SettingsChoice(HiddenLevel.SearchOnly, stringResource(R.string.settings_hidden_apps_choice_search_only)),
            SettingsChoice(HiddenLevel.Never, stringResource(R.string.settings_hidden_apps_choice_never)),
        ),
        selected = item.level,
        onSelect = onSelect,
        onDismiss = onDismiss,
    )
}

@Preview
@Composable
private fun HiddenLevelDialogPreview() {
    DastLauncherTheme {
        HiddenLevelDialog(item = HiddenAppsPreviewData.apps.first(), onSelect = {}, onDismiss = {})
    }
}

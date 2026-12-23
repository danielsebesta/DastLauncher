package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsValueRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

@Composable
internal fun TextSettingsPage(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var choosingFont by rememberSaveable { mutableStateOf(false) }
    var choosingSize by rememberSaveable { mutableStateOf(false) }
    val appearance = state.appearance
    val enabled = !state.isLoading
    SettingsPageColumn(modifier = modifier) {
        SettingsCardGroup {
            setting(SearchableSetting.Font) {
                SettingsValueRow(
                    title = stringResource(R.string.settings_font_title),
                    value = currentFontLabel(appearance),
                    onClick = { choosingFont = true },
                    enabled = enabled,
                )
            }
            setting(SearchableSetting.FontSize) {
                SettingsValueRow(
                    title = stringResource(R.string.settings_font_size_title),
                    value = stringResource(appearance.fontSize.label()),
                    onClick = { choosingSize = true },
                    enabled = enabled,
                )
            }
            setting(SearchableSetting.Language) { AppearanceLanguageRow(enabled) }
        }
    }
    if (choosingFont) {
        FontChoiceDialog(
            appearance = appearance,
            onSelect = { choice ->
                choosingFont = false
                choice.font?.let { onEvent(SettingsEvent.FontSelected(it)) }
            },
            onAddFile = {
                choosingFont = false
                onEvent(SettingsEvent.FontFilePickRequested)
            },
            onRemoveFile = {
                choosingFont = false
                onEvent(SettingsEvent.CustomFontRemoved)
            },
            onDismiss = { choosingFont = false },
        )
    }
    if (choosingSize) {
        FontSizeChoiceDialog(
            selected = appearance.fontSize,
            onSelect = {
                choosingSize = false
                onEvent(SettingsEvent.FontSizeSelected(it))
            },
            onDismiss = { choosingSize = false },
        )
    }
    state.fontImportError?.let { reason ->
        FontImportErrorDialog(reason = reason) { onEvent(SettingsEvent.FontImportErrorDismissed) }
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun TextSettingsPagePreview() {
    DastLauncherTheme { TextSettingsPage(state = SettingsPreviewData.text, onEvent = {}) }
}

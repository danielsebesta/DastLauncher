package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsValueRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

/**
 * The web search engine (search spec rules 58 and 59; DastLauncher only hands the query to the browser) and the
 * same source switches the search field's menu offers, written to the same store.
 */
@Composable
internal fun SearchSettingsPage(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var choosingEngine by rememberSaveable { mutableStateOf(false) }
    val engine = WebEngine.byId(state.webEngineId) ?: WebEngine.Default
    SettingsPageColumn(modifier = modifier) {
        SettingsCardGroup {
            setting(SearchableSetting.WebSearchEngine) {
                SettingsValueRow(
                    title = stringResource(R.string.settings_web_engine_title),
                    value = engine.displayName(),
                    onClick = { choosingEngine = true },
                    enabled = !state.isLoading,
                )
            }
            searchSourceRows(state, onEvent)
        }
    }
    if (choosingEngine) {
        SettingsChoiceDialog(
            title = stringResource(R.string.settings_web_engine_title),
            choices = (listOf(WebEngine.None) + WebEngine.Defaults.filterNot { it == WebEngine.None }).map {
                SettingsChoice(
                    value = it,
                    label = it.displayName(),
                    summary = if (it == WebEngine.None) {
                        stringResource(R.string.settings_web_engine_none_summary)
                    } else {
                        null
                    },
                )
            },
            selected = engine,
            onSelect = {
                choosingEngine = false
                onEvent(SettingsEvent.WebEngineSelected(it.id))
            },
            onDismiss = { choosingEngine = false },
        )
    }
}

private fun SettingsCardGroupScope.searchSourceRows(state: SettingsUiState, onEvent: (SettingsEvent) -> Unit) {
    setting(SearchableSetting.SearchContacts) {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_search_contacts_title),
            checked = state.searchContacts,
            onCheckedChange = { onEvent(SettingsEvent.SearchContactsChanged(it)) },
            enabled = !state.isLoading,
        )
    }
    setting(SearchableSetting.SearchSuggestions) {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_search_suggestions_title),
            checked = state.searchSuggestions,
            onCheckedChange = { onEvent(SettingsEvent.SearchSuggestionsChanged(it)) },
            enabled = !state.isLoading,
        )
    }
    setting(SearchableSetting.SearchCalculator) {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_search_calculator_title),
            checked = state.searchCalculator,
            onCheckedChange = { onEvent(SettingsEvent.SearchCalculatorChanged(it)) },
            enabled = !state.isLoading,
        )
    }
}

/** Engines are brand names and read the same in every language, except the system's own action. */
@Composable
private fun WebEngine.displayName(): String =
    when {
        this == WebEngine.None -> stringResource(R.string.settings_web_engine_none)
        address == null -> stringResource(R.string.settings_web_engine_system)
        else -> name
    }

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SearchSettingsPagePreview() {
    DastLauncherTheme {
        SearchSettingsPage(state = SettingsUiState(isLoading = false), onEvent = {})
    }
}

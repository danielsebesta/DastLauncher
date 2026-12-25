package dev.sebesta.dastlauncher.feature.settings.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsValueRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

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
        val contacts = rememberContactsAccess { granted ->
            if (!granted) onEvent(SettingsEvent.SearchContactsChanged(false))
        }
        SettingsSwitchRow(
            title = stringResource(R.string.settings_search_contacts_title),
            summary = if (state.searchContacts && !contacts.granted) {
                stringResource(R.string.settings_search_contacts_needs_access)
            } else {
                null
            },
            checked = state.searchContacts && contacts.granted,
            onCheckedChange = { on ->
                onEvent(SettingsEvent.SearchContactsChanged(on))
                if (on) contacts.request()
            },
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

@Composable
internal fun WebEngine.displayName(): String =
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

@Composable
private fun rememberContactsAccess(onResult: (Boolean) -> Unit): ContactsAccess {
    val context = LocalContext.current
    var granted by remember { mutableStateOf(context.hasContactsPermission()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { granted = context.hasContactsPermission() }
    val currentOnResult by rememberUpdatedState(onResult)
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { result ->
        granted = result
        currentOnResult(result)
    }
    return ContactsAccess(granted) {
        if (!granted) request.launch(Manifest.permission.READ_CONTACTS)
    }
}

private class ContactsAccess(val granted: Boolean, val request: () -> Unit)

private fun Context.hasContactsPermission(): Boolean =
    checkSelfPermission(Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED

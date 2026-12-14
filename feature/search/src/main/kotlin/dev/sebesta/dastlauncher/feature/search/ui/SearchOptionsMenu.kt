package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.data.search.typed.WebEngine
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.SearchEvent
import dev.sebesta.dastlauncher.feature.search.SearchMenuState
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

internal const val SEARCH_OPTIONS_MENU_TAG = "searchOptionsMenu"

/**
 * The search-field menu (parity S10): engine, contacts, empty-field suggestions, calculator and swipe-up.
 * A plain menu, with no expressive motion, because these are settings.
 */
@Composable
internal fun SearchOptionsMenu(
    menu: SearchMenuState,
    onEvent: (SearchEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var optionsOpen by rememberSaveable { mutableStateOf(false) }
    var enginesOpen by rememberSaveable { mutableStateOf(false) }
    Row(modifier = modifier) {
        IconButton(
            onClick = { optionsOpen = true },
            modifier = Modifier.requiredSize(Sizes.MinTouchTarget),
        ) {
            Icon(
                painter = painterResource(R.drawable.search_ic_options),
                contentDescription = stringResource(R.string.search_action_options),
            )
        }
        DropdownMenu(
            expanded = optionsOpen && !enginesOpen,
            onDismissRequest = { optionsOpen = false },
            modifier = Modifier.testTag(SEARCH_OPTIONS_MENU_TAG),
        ) {
            SearchOptionRows(
                menu = menu,
                onEvent = onEvent,
                onOpenEngines = { enginesOpen = true },
            )
        }
        DropdownMenu(
            expanded = enginesOpen,
            onDismissRequest = { enginesOpen = false },
        ) {
            SearchEngineRows(
                selectedId = menu.engineId,
                onSelect = { id ->
                    enginesOpen = false
                    optionsOpen = false
                    onEvent(SearchEvent.MenuChange.Engine(id))
                },
            )
        }
    }
}

@Composable
private fun SearchOptionRows(
    menu: SearchMenuState,
    onEvent: (SearchEvent) -> Unit,
    onOpenEngines: () -> Unit,
) {
    Column {
        DropdownMenuItem(
            text = {
                Column {
                    Text(text = stringResource(R.string.search_menu_engine))
                    Text(
                        text = searchEngineLabel(menu.engineId),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            onClick = onOpenEngines,
            modifier = Modifier.heightIn(min = Sizes.MinTouchTarget),
        )
        OptionRow(stringResource(R.string.search_menu_contacts), menu.contacts) {
            onEvent(SearchEvent.MenuChange.Contacts(it))
        }
        OptionRow(stringResource(R.string.search_menu_suggestions), menu.suggestions) {
            onEvent(SearchEvent.MenuChange.Suggestions(it))
        }
        OptionRow(stringResource(R.string.search_menu_calculator), menu.calculator) {
            onEvent(SearchEvent.MenuChange.Calculator(it))
        }
        OptionRow(stringResource(R.string.search_menu_swipe_up), menu.swipeUpToSearch) {
            onEvent(SearchEvent.MenuChange.SwipeUp(it))
        }
    }
}

@Composable
private fun OptionRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    DropdownMenuItem(
        text = { Text(text = label) },
        onClick = { onCheckedChange(!checked) },
        trailingIcon = { Checkbox(checked = checked, onCheckedChange = null) },
        modifier = Modifier.heightIn(min = Sizes.MinTouchTarget),
    )
}

@Composable
private fun SearchEngineRows(selectedId: String, onSelect: (String) -> Unit) {
    Column {
        Text(
            text = stringResource(R.string.search_menu_engine_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = Spacing.Large, vertical = Spacing.Small),
        )
        menuEngines().forEach { engine ->
            EngineRow(engine = engine, selected = engine.id == selectedId, onSelect = { onSelect(engine.id) })
        }
    }
}

@Composable
private fun EngineRow(engine: WebEngine, selected: Boolean, onSelect: () -> Unit) {
    DropdownMenuItem(
        text = {
            Column {
                Text(text = searchEngineLabel(engine.id))
                if (engine == WebEngine.None) {
                    Text(
                        text = stringResource(R.string.search_engine_none_summary),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        onClick = onSelect,
        trailingIcon = { RadioButton(selected = selected, onClick = null) },
        modifier = Modifier.heightIn(min = Sizes.MinTouchTarget),
    )
}

/** None first, then the shipped engines, matching the settings list. */
private fun menuEngines(): List<WebEngine> =
    listOf(WebEngine.None) + WebEngine.Defaults.filter { it != WebEngine.None }

@Preview(widthDp = 360)
@Composable
private fun SearchOptionsMenuPreview() {
    SearchPreviewTheme {
        SearchOptionsMenu(menu = SearchMenuState(), onEvent = {})
    }
}

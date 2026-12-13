package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsSwitchRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsValueRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.settings.HomeSettings
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState

/**
 * The Home rows this version can apply: the home role, which is also the way out to another launcher (settings spec
 * rule 12), the thumb side (rule 39), the favourite labels (rule 37), the rail with its tick (home and rail spec
 * rules 19 and 30), the suggested most-used apps (parity H5) and sorting inside a letter by usage (parity L6).
 */
@Composable
internal fun HomeSettingsPage(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var choosingThumbSide by remember { mutableStateOf(false) }
    val enabled = !state.isLoading
    LazyColumn(modifier = modifier) {
        item(key = "home-app") { HomeAppRow(state, onEvent, enabled) }
        item(key = "thumb-side") {
            SettingsValueRow(
                title = stringResource(R.string.settings_thumb_side_title),
                value = stringResource(state.home.thumbSide.label()),
                onClick = { choosingThumbSide = true },
                enabled = enabled,
            )
        }
        homeSwitchRows(state, onEvent, enabled)
    }
    if (choosingThumbSide) {
        ThumbSideDialog(
            selected = state.home.thumbSide,
            onSelect = { side ->
                choosingThumbSide = false
                onEvent(SettingsEvent.ThumbSideSelected(side))
            },
            onDismiss = { choosingThumbSide = false },
        )
    }
}

/** The Home page's switches: favourite labels, the rail with its tick, and the usage-based orderings (H5, L6). */
private fun LazyListScope.homeSwitchRows(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    enabled: Boolean,
) {
    item(key = "favourite-labels") {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_favourite_labels_title),
            summary = stringResource(R.string.settings_favourite_labels_summary),
            checked = state.home.showFavouriteLabels,
            onCheckedChange = { onEvent(SettingsEvent.ShowFavouriteLabelsChanged(it)) },
            enabled = enabled,
        )
    }
    item(key = "rail") {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_rail_title),
            summary = stringResource(R.string.settings_rail_summary),
            checked = state.home.showRail,
            onCheckedChange = { onEvent(SettingsEvent.ShowRailChanged(it)) },
            enabled = enabled,
        )
    }
    item(key = "tick") {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_tick_title),
            summary = stringResource(R.string.settings_tick_summary),
            checked = state.home.tickPerLetter,
            onCheckedChange = { onEvent(SettingsEvent.TickPerLetterChanged(it)) },
            enabled = enabled && state.home.showRail,
        )
    }
    item(key = "suggestions") {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_suggestions_title),
            summary = stringResource(R.string.settings_suggestions_summary),
            checked = state.home.showSuggestions,
            onCheckedChange = { onEvent(SettingsEvent.ShowSuggestionsChanged(it)) },
            enabled = enabled,
        )
    }
    item(key = "sort-by-usage") {
        SettingsSwitchRow(
            title = stringResource(R.string.settings_sort_by_usage_title),
            summary = stringResource(R.string.settings_sort_by_usage_summary),
            checked = state.home.sortWithinSectionByUsage,
            onCheckedChange = { onEvent(SettingsEvent.SortWithinSectionByUsageChanged(it)) },
            enabled = enabled,
        )
    }
}

@Composable
private fun HomeAppRow(state: SettingsUiState, onEvent: (SettingsEvent) -> Unit, enabled: Boolean) {
    SettingsNavigationRow(
        title = stringResource(R.string.settings_home_app_title),
        summary = stringResource(
            if (state.isHomeApp) R.string.settings_home_app_is_home else R.string.settings_home_app_is_not_home,
        ),
        onClick = { onEvent(SettingsEvent.OpenHomeSettingsRequested) },
        enabled = enabled,
    )
}

@Composable
private fun ThumbSideDialog(selected: ThumbSide, onSelect: (ThumbSide) -> Unit, onDismiss: () -> Unit) {
    SettingsChoiceDialog(
        title = stringResource(R.string.settings_thumb_side_title),
        choices = ThumbSide.entries.map { SettingsChoice(it, stringResource(it.label())) },
        selected = selected,
        onSelect = onSelect,
        onDismiss = onDismiss,
    )
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun HomeSettingsPagePreview() {
    DastLauncherTheme {
        HomeSettingsPage(state = SettingsUiState(isHomeApp = true, isLoading = false), onEvent = {})
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun HomeSettingsPageNotHomePreview() {
    DastLauncherTheme {
        HomeSettingsPage(
            state = SettingsUiState(
                home = HomeSettings(thumbSide = ThumbSide.Left, showFavouriteLabels = false, showRail = false),
                isHomeApp = false,
                isLoading = false,
            ),
            onEvent = {},
        )
    }
}

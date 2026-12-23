package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.glance.GlanceClockStyle
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.modes.ModesRootSummary
import dev.sebesta.dastlauncher.feature.settings.search.directEvent

@Composable
internal fun SettingsRootList(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
    clockStyle: GlanceClockStyle = GlanceClockStyle.Default,
    modes: ModesRootSummary = ModesRootSummary.Automatic,
) {
    val query = rememberTextFieldState(state.searchQuery)
    SearchQuerySync(query, state.searchQuery, onEvent)
    val focus = LocalFocusManager.current
    val itemEffects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>().takeUnless { DastTheme.reducedMotion }
    val itemPlacement = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>().takeUnless {
        DastTheme.reducedMotion
    }
    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        item(key = "search") { SettingsSearchField(query) }
        if (state.searchQuery.isBlank()) {
            SettingsRootGroup.entries.forEach { group ->
                item(key = "group-${group.name}") {
                    Box(Modifier.animateItem(itemEffects, itemPlacement, itemEffects)) {
                        SettingsSectionGroup(group, state, onEvent, clockStyle, modes)
                    }
                }
            }
        } else {
            item(key = "search-results") {
                Box(Modifier.animateItem(itemEffects, itemPlacement, itemEffects)) {
                    SettingsSearchResults(
                        query = state.searchQuery,
                        results = state.searchResults,
                        onOpen = { entry ->
                            focus.clearFocus()
                            onEvent(entry.directEvent() ?: SettingsEvent.SearchResultOpened(entry))
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchQuerySync(field: TextFieldState, query: String, onEvent: (SettingsEvent) -> Unit) {
    val currentOnEvent by rememberUpdatedState(onEvent)
    val initial by rememberUpdatedState(query)
    LaunchedEffect(field) {
        var sent = initial
        snapshotFlow { field.text.toString() }.collect { text ->
            if (text != sent) {
                sent = text
                currentOnEvent(SettingsEvent.SearchQueryChanged(text))
            }
        }
    }
    BackHandler(enabled = field.text.isNotEmpty()) { field.clearText() }
}

@Composable
private fun SettingsSectionGroup(
    group: SettingsRootGroup,
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    clockStyle: GlanceClockStyle,
    modes: ModesRootSummary,
) {
    SettingsGroup(stringResource(group.heading)) {
        SettingsCardGroup {
            group.sections.filter { it != SettingsSection.Privacy || state.privateSpaceSupported }.forEach { section ->
                val action = section.action
                if (action == null) {
                    unindexed { SettingsSectionRow(section, state, onEvent, clockStyle, modes) }
                } else {
                    setting(action) { SettingsSectionRow(section, state, onEvent, clockStyle, modes) }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionRow(
    section: SettingsSection,
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    clockStyle: GlanceClockStyle,
    modes: ModesRootSummary,
) {
    SettingsNavigationRow(
        title = stringResource(section.title),
        onClick = {
            val event = section.action?.directEvent() ?: section.page?.let(SettingsEvent::PageOpened)
            event?.let(onEvent)
        },
        summary = section.value(state, clockStyle, modes),
        enabled = !state.isLoading,
        showChevron = section.page != null,
        leadingContent = {
            Icon(
                imageVector = section.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(Sizes.RowIcon),
            )
        },
    )
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SettingsRootListPreview() {
    DastLauncherTheme {
        SettingsRootList(state = SettingsUiState(isLoading = false), onEvent = {})
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SettingsRootListLoadingPreview() {
    DastLauncherTheme {
        SettingsRootList(state = SettingsUiState(), onEvent = {})
    }
}

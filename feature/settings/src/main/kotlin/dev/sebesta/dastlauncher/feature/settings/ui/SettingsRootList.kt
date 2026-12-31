package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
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
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.search.directEvent

@Composable
internal fun SettingsRootList(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
    list: LazyListState = rememberLazyListState(),
) {
    val query = rememberTextFieldState(state.searchQuery)
    SearchQuerySync(query, state.searchQuery, onEvent)
    val focus = LocalFocusManager.current
    val itemEffects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>().takeUnless { DastTheme.reducedMotion }
    val itemPlacement = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>().takeUnless {
        DastTheme.reducedMotion
    }
    LazyColumn(
        modifier = modifier,
        state = list,
        contentPadding = PaddingValues(top = Spacing.Small),
        verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        item(key = "search") { SettingsSearchField(query) }
        if (state.searchQuery.isBlank()) {
            if (!state.isLoading && !state.isHomeApp) {
                item(key = "not-home") {
                    Box(Modifier.animateItem(itemEffects, itemPlacement, itemEffects)) { NotHomeGroup(onEvent) }
                }
            }
            SettingsRootGroup.entries.forEach { group ->
                item(key = "group-${group.name}") {
                    Box(Modifier.animateItem(itemEffects, itemPlacement, itemEffects)) {
                        SettingsSectionGroup(group, state, onEvent)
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
        item(key = "end") { Spacer(Modifier.endsAboveNavigationBar()) }
    }
}

@Composable
private fun NotHomeGroup(onEvent: (SettingsEvent) -> Unit) {
    SettingsCardGroup {
        unindexed {
            SettingsNavigationRow(
                title = stringResource(R.string.onboarding_welcome_set_as_home),
                summary = stringResource(R.string.settings_home_app_is_not_home),
                onClick = { onEvent(SettingsEvent.OpenHomeSettingsRequested) },
                leadingContent = { SettingsSectionIcon(SettingsSection.Home) },
            )
        }
        unindexed {
            SettingsNavigationRow(
                title = stringResource(R.string.settings_try_home_title),
                summary = stringResource(R.string.settings_try_home_summary),
                onClick = { onEvent(SettingsEvent.TryHomeRequested) },
                leadingContent = { SettingsSectionIcon(SettingsSection.Gestures) },
            )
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
) {
    SettingsCardGroup {
        group.sections.filter { it != SettingsSection.Privacy || state.privateSpaceSupported }.forEach { section ->
            val action = section.action
            if (action == null) {
                unindexed { SettingsSectionRow(section, state, onEvent) }
            } else {
                setting(action) { SettingsSectionRow(section, state, onEvent) }
            }
        }
    }
}

@Composable
private fun SettingsSectionRow(
    section: SettingsSection,
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
) {
    SettingsNavigationRow(
        title = stringResource(section.title),
        onClick = {
            val event = section.action?.directEvent() ?: section.page?.let(SettingsEvent::PageOpened)
            event?.let(onEvent)
        },
        summary = stringResource(section.summary),
        enabled = !state.isLoading,
        leadingContent = { SettingsSectionIcon(section) },
    )
}

@Composable
private fun SettingsSectionIcon(section: SettingsSection) {
    Icon(
        imageVector = section.icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(Sizes.RowIcon),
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

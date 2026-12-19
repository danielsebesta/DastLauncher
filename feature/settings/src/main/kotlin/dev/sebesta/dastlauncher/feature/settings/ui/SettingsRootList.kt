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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCatalog
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsPage
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.modes.ModesRootSummary
import dev.sebesta.dastlauncher.data.icons.R as IconsR

/** Every settings section, kept in the order of settings spec rule 25. */
@Composable
internal fun SettingsRootList(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
    // The Modes row's summary (pinned/active/automatic), from ModesNavigation.rootSummary over
    // ModesViewModel.state. Null until the host collects it: the row then shows no summary, never a
    // wrong one. A parameter rather than a view model here keeps the previews below Hilt-free.
    modesSummary: ModesRootSummary? = null,
) {
    val groups = listOf(
        R.string.settings_group_personalisation to
            listOf(SettingsSection.Appearance, SettingsSection.Home, SettingsSection.Modes),
        R.string.settings_group_features to listOf(
            SettingsSection.Search,
            SettingsSection.Notifications,
            SettingsSection.Gestures,
        ),
        R.string.settings_group_privacy to
            listOf(SettingsSection.Privacy, SettingsSection.Backup, SettingsSection.About),
    )
    val fontFamily = remember { FontFamily(Font(IconsR.font.material_symbols_rounded_subset)) }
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
            groups.forEach { (heading, sections) ->
                item(key = "group-$heading") {
                    Box(Modifier.animateItem(itemEffects, itemPlacement, itemEffects)) {
                        SettingsSectionGroup(heading, sections, state, onEvent, fontFamily, modesSummary)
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
                            onEvent(SettingsEvent.SearchResultOpened(entry))
                        },
                    )
                }
            }
        }
    }
}

/** Sends what is typed to the view model, and lets Back empty the field before it leaves settings. */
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
    heading: Int,
    sections: List<SettingsSection>,
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    fontFamily: FontFamily,
    modesSummary: ModesRootSummary?,
) {
    SettingsGroup(stringResource(heading)) {
        SettingsCardGroup {
            // A section with no page on this device (Profiles and privacy below Android 15) is left out rather
            // than shown as a disabled "coming soon" row.
            unindexed(sections.filter { it.pageFor(state) != null }) { section ->
                val page = section.pageFor(state)
                // Only Modes carries a live summary today; it wraps like any summary at 200% font and
                // TalkBack reads it as part of the one row stop, so no extra semantics are needed.
                val modesText = if (section == SettingsSection.Modes) modesSummary?.summaryText() else null
                SettingsNavigationRow(
                    title = stringResource(section.title),
                    onClick = { page?.let { onEvent(SettingsEvent.PageOpened(it)) } },
                    summary = modesText,
                    enabled = page != null && !state.isLoading,
                    showChevron = page != null,
                    leadingContent = { SettingsSectionBadge(section, fontFamily) },
                )
            }
        }
    }
}

/**
 * The page a section opens today; "Profiles and privacy" has content only on Android 15+, where its Private
 * space rows exist (app index spec rule 48), so below that the section is not listed.
 */
private fun SettingsSection.pageFor(state: SettingsUiState): SettingsPage? =
    page.takeIf { this != SettingsSection.Privacy || state.privateSpaceSupported }

/**
 * A section's symbol as a plain leading icon, no tile: the root then speaks the same row language as the pages it
 * opens, where rows carry no badges.
 */
@Composable
private fun SettingsSectionBadge(section: SettingsSection, fontFamily: FontFamily) {
    section.vector?.let { vector ->
        Icon(
            imageVector = vector,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(Sizes.RowIcon),
        )
        return
    }
    val codepoint = MaterialSymbolCatalog.codepointOf(section.symbol) ?: return
    // The glyph's line is sized in dp like its box: a font-scaled line height would push it out of the 24 dp slot.
    val iconSize = with(LocalDensity.current) { Sizes.RowIcon.toSp() }
    Box(
        modifier = Modifier
            .size(Sizes.RowIcon)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = String(Character.toChars(codepoint)),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontFamily = fontFamily,
            fontSize = iconSize,
            lineHeight = iconSize,
        )
    }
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

package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.SectionHeader
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.data.icons.symbols.MaterialSymbolCatalog
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsPage
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.core.designsystem.R as DesignSystemR
import dev.sebesta.dastlauncher.data.icons.R as IconsR

/** Every settings section, kept in the order of settings spec rule 25. */
@Composable
internal fun SettingsRootList(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val comingSoon = stringResource(R.string.settings_coming_soon)
    val groups = listOf(
        R.string.settings_group_personalisation to listOf(SettingsSection.Appearance, SettingsSection.Home),
        R.string.settings_group_features to listOf(
            SettingsSection.Search,
            SettingsSection.Notifications,
            SettingsSection.Gestures,
        ),
        R.string.settings_group_privacy to
            listOf(SettingsSection.Privacy, SettingsSection.Backup, SettingsSection.About),
    )
    val colorPairs = listOf(
        MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer,
        MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer,
        MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer,
    )
    val fontFamily = remember { FontFamily(Font(IconsR.font.material_symbols_rounded_subset)) }
    val query = rememberTextFieldState(state.searchQuery)
    SearchQuerySync(query, state.searchQuery, onEvent)
    val focus = LocalFocusManager.current
    LazyColumn(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        item(key = "search") { SettingsSearchField(query) }
        if (state.searchQuery.isBlank()) {
            groups.forEach { (heading, sections) ->
                item(key = "group-$heading") {
                    SettingsSectionGroup(heading, sections, comingSoon, state, onEvent, colorPairs, fontFamily)
                }
            }
        } else {
            item(key = "search-results") {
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
    comingSoon: String,
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    colorPairs: List<Pair<Color, Color>>,
    fontFamily: FontFamily,
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        SectionHeader(stringResource(heading), backdrop = Backdrop.Surface)
        SettingsCardGroup {
            unindexed(sections) { section ->
                val page = section.pageFor(state)
                val tint = colorPairs[SettingsSection.entries.indexOf(section) % colorPairs.size]
                ListItem(
                    onClick = { page?.let { onEvent(SettingsEvent.PageOpened(it)) } },
                    modifier = Modifier.semantics { role = Role.Button },
                    enabled = page != null && !state.isLoading,
                    leadingContent = { SettingsSectionBadge(section.symbol, tint.first, tint.second, fontFamily) },
                    trailingContent = if (page != null) {
                        {
                            Icon(
                                painter = painterResource(DesignSystemR.drawable.designsystem_ic_chevron_end),
                                contentDescription = null,
                            )
                        }
                    } else {
                        null
                    },
                    supportingContent = if (page == null) {
                        { Text(text = comingSoon, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    } else {
                        null
                    },
                    verticalAlignment = Alignment.CenterVertically,
                    colors = ListItemDefaults.colors(
                        containerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                    ),
                ) { Text(text = stringResource(section.title)) }
            }
        }
    }
}

/**
 * The page a section opens today; "Profiles and privacy" has content only on Android 15+, where its Private
 * space rows exist (app index spec rule 48), so below that it keeps saying "Coming soon".
 */
private fun SettingsSection.pageFor(state: SettingsUiState): SettingsPage? =
    page.takeIf { this != SettingsSection.Privacy || state.privateSpaceSupported }

@Composable
private fun SettingsSectionBadge(
    symbol: String,
    containerColor: Color,
    contentColor: Color,
    fontFamily: FontFamily,
) {
    val codepoint = MaterialSymbolCatalog.codepointOf(symbol) ?: return
    Box(
        modifier = Modifier
            .size(Sizes.AppIcon)
            .clip(MaterialTheme.shapes.small)
            .background(containerColor)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = String(Character.toChars(codepoint)),
            color = contentColor,
            fontFamily = fontFamily,
            fontSize = Sizes.RowIcon.value.sp,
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

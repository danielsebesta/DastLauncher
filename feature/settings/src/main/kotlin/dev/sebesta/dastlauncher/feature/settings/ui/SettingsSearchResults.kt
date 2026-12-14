package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.EmptyState
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.path
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting

/** What the search found, each with the path of its page, or a line saying nothing matches (spec rule 33). */
@Composable
internal fun SettingsSearchResults(
    query: String,
    results: List<SearchableSetting>,
    onOpen: (SearchableSetting) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (results.isEmpty()) {
        EmptyState(
            title = stringResource(R.string.settings_search_no_match),
            modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
            message = query,
            backdrop = Backdrop.Surface,
        )
    } else {
        SettingsCardGroup(modifier) {
            unindexed(results) { entry ->
                SettingsNavigationRow(
                    title = stringResource(entry.title),
                    summary = pathText(entry),
                    onClick = { onOpen(entry) },
                )
            }
        }
    }
}

@Composable
private fun pathText(entry: SearchableSetting): String {
    val names = entry.page.path().map { stringResource(it) }
    return if (names.size == 1) names[0] else stringResource(R.string.settings_search_path, names[0], names[1])
}

@Preview(widthDp = 360)
@Composable
private fun SettingsSearchResultsPreview() {
    DastLauncherTheme {
        SettingsSearchResults(
            query = "icon",
            results = listOf(SearchableSetting.IconShape, SearchableSetting.IconsMaterialYou),
            onOpen = {},
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun SettingsSearchNoResultsPreview() {
    DastLauncherTheme { SettingsSearchResults(query = "zzz", results = emptyList(), onOpen = {}) }
}

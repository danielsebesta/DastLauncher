package dev.sebesta.dastlauncher.feature.search

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.feature.search.preview.PreviewSearchConditions
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewData
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

@PreviewSearchConditions
@Composable
private fun SearchScreenResultsPreview() {
    SearchPreviewTheme { SearchScreen(state = SearchPreviewData.results, onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SearchScreenEmptyPreview() {
    SearchPreviewTheme { SearchScreen(state = SearchPreviewData.empty, onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SearchScreenSuggestionsPreview() {
    SearchPreviewTheme { SearchScreen(state = SearchPreviewData.suggestions, onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SearchScreenRecentlyInstalledPreview() {
    SearchPreviewTheme { SearchScreen(state = SearchPreviewData.recentlyInstalled, onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SearchScreenCalculationPreview() {
    SearchPreviewTheme { SearchScreen(state = SearchPreviewData.calculation, onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SearchScreenNoResultsPreview() {
    SearchPreviewTheme { SearchScreen(state = SearchPreviewData.noResults, onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SearchScreenPermissionBannerPreview() {
    SearchPreviewTheme { SearchScreen(state = SearchPreviewData.permissionBanner, onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SearchScreenFieldAtTopPreview() {
    SearchPreviewTheme { SearchScreen(state = SearchPreviewData.resultsFieldAtTop, onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SearchScreenCommandListPreview() {
    SearchPreviewTheme { SearchScreen(state = SearchPreviewData.commandList, onEvent = {}) }
}

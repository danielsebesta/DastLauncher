package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.EmptyState
import dev.sebesta.dastlauncher.core.designsystem.component.SectionHeader
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.SearchEvent
import dev.sebesta.dastlauncher.feature.search.SearchUiState
import dev.sebesta.dastlauncher.feature.search.model.FieldPosition
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.preview.PreviewSearchConditions
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewData
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

/** The results. They start next to the field and grow away from it: with the field at the bottom, upwards. */
@Composable
internal fun ResultsList(
    state: SearchUiState,
    onEvent: (SearchEvent) -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
) {
    val reverse = state.fieldPosition == FieldPosition.Bottom
    val entries = state.resultEntries(reverse)
    LazyColumn(
        modifier = modifier.semantics { isTraversalGroup = true },
        state = listState,
        contentPadding = PaddingValues(vertical = Spacing.Small),
        reverseLayout = reverse,
    ) {
        items(entries, key = { it.item.key }) { entry ->
            Box(modifier = Modifier.semantics { traversalIndex = entry.order.toFloat() }) {
                ResultItemContent(item = entry.item, onEvent = onEvent)
            }
        }
    }
}

@Composable
private fun ResultItemContent(item: ResultItem, onEvent: (SearchEvent) -> Unit) {
    when (item) {
        is ResultItem.SourceHeading ->
            SectionHeader(text = stringResource(item.source.labelRes()), backdrop = Backdrop.Surface)

        ResultItem.SuggestionsHeading ->
            SectionHeader(text = stringResource(R.string.search_suggestions_heading), backdrop = Backdrop.Surface)

        is ResultItem.Row -> RowContent(item, onEvent)

        is ResultItem.ShowAll -> ShowAllRow(item, onEvent)

        is ResultItem.Banner -> BannerCard(
            banner = item.banner,
            blocked = item.blocked,
            onConfirm = { onEvent(SearchEvent.BannerConfirmed(item.banner)) },
            onDismiss = { onEvent(SearchEvent.BannerDismissed(item.banner)) },
        )

        ResultItem.Hint -> MessageLine(stringResource(R.string.search_hint_empty))

        ResultItem.LoadingApps -> MessageLine(stringResource(R.string.search_loading_apps))

        is ResultItem.NoResults -> EmptyState(
            title = stringResource(R.string.search_no_results, item.text),
            message = stringResource(R.string.search_no_results_hint),
            backdrop = Backdrop.Surface,
        )

        is ResultItem.StoreSearch -> StoreSearchRow(
            text = item.text,
            store = item.store,
            onClick = { onEvent(SearchEvent.StoreSearchClicked(item.text)) },
        )

        is ResultItem.Filters -> FilterChipsRow(
            sources = item.sources,
            selected = item.selected,
            onSelect = { onEvent(SearchEvent.FilterSelected(it)) },
        )
    }
}

@Composable
private fun RowContent(item: ResultItem.Row, onEvent: (SearchEvent) -> Unit) {
    when (val row = item.row) {
        is SearchRow.App -> AppResultRow(row, item.highlighted, onClick = { onEvent(SearchEvent.AppClicked(row)) })

        is SearchRow.Contact ->
            ContactResultRow(row, item.highlighted, onClick = { onEvent(SearchEvent.ContactClicked(row)) })

        is SearchRow.Shortcut ->
            ShortcutResultRow(row, item.highlighted, onClick = { onEvent(SearchEvent.ShortcutClicked(row)) })

        is SearchRow.Settings ->
            SettingsResultRow(row, item.highlighted, onClick = { onEvent(SearchEvent.SettingsClicked(row)) })

        is SearchRow.SystemSetting ->
            SystemSettingResultRow(row, item.highlighted, onClick = { onEvent(SearchEvent.SystemSettingClicked(row)) })

        is SearchRow.PrivateSpace ->
            PrivateSpaceResultRow(row, item.highlighted, onClick = { onEvent(SearchEvent.PrivateSpaceClicked(row)) })

        is SearchRow.Command ->
            CommandResultRow(row, item.highlighted, onClick = { onEvent(SearchEvent.CommandClicked(row.command)) })

        is SearchRow.Calculation ->
            CalculationResultRow(row, item.highlighted, onCopy = { onEvent(SearchEvent.ResultCopied(it)) })

        is SearchRow.Conversion ->
            ConversionResultRow(row, item.highlighted, onCopy = { onEvent(SearchEvent.ResultCopied(it)) })

        is SearchRow.TimeZone ->
            TimeZoneResultRow(row, item.highlighted, onCopy = { onEvent(SearchEvent.ResultCopied(it)) })
    }
}

@Composable
private fun ShowAllRow(item: ResultItem.ShowAll, onEvent: (SearchEvent) -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.Small),
        contentAlignment = Alignment.CenterStart,
    ) {
        TextButton(onClick = { onEvent(SearchEvent.FilterSelected(item.source)) }) {
            Text(text = stringResource(R.string.search_show_all, item.count))
        }
    }
}

@Composable
private fun MessageLine(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.MinTouchTarget)
            .padding(horizontal = Spacing.Large, vertical = Spacing.Small),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Start,
        )
    }
}

@PreviewSearchConditions
@Composable
private fun ResultsListPreview() {
    SearchPreviewTheme { ResultsList(state = SearchPreviewData.results, onEvent = {}) }
}

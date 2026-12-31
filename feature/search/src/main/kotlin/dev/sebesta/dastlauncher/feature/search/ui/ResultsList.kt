package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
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
import dev.sebesta.dastlauncher.core.designsystem.illustration.Illustration
import dev.sebesta.dastlauncher.core.designsystem.motion.AnimatedStateContent
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.SearchEvent
import dev.sebesta.dastlauncher.feature.search.SearchUiState
import dev.sebesta.dastlauncher.feature.search.model.FieldPosition
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.preview.PreviewSearchConditions
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewData
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

@Composable
internal fun ResultsList(
    state: SearchUiState,
    onEvent: (SearchEvent) -> Unit,
    modifier: Modifier = Modifier,
    entries: List<ResultEntry>? = null,
    listState: LazyListState = rememberLazyListState(),
    compactBanners: Boolean = false,
    contactPhotoLoader: ContactPhotoLoader? = null,
    onOpenAppOptions: (AppEntryId) -> Unit = {},
) {
    val rows = @Composable { shown: SearchUiState, shownEntries: List<ResultEntry>, scroll: LazyListState ->
        ResultRows(
            entries = shownEntries,
            listState = scroll,
            reverse = shown.fieldPosition == FieldPosition.Bottom,
        ) { item ->
            ResultItemContent(
                item = item,
                onEvent = onEvent,
                compactBanners = compactBanners,
                contactPhotoLoader = contactPhotoLoader,
                onOpenAppOptions = onOpenAppOptions,
            )
        }
    }
    Box(modifier) {
        val phase = state.bodyPhase()
        if (phase.isAnswer) {
            key(phase) {
                val scroll = if (phase == SearchBodyPhase.Results) listState else rememberLazyListState()
                rows(state, entries ?: rememberResultEntries(state), scroll)
            }
        } else {
            WaitingContent(state) { shownState ->
                rows(shownState, rememberResultEntries(shownState), rememberLazyListState())
            }
        }
    }
}

@Composable
private fun rememberResultEntries(state: SearchUiState): List<ResultEntry> =
    remember(state) { state.resultEntries(state.fieldPosition == FieldPosition.Bottom) }

@Composable
private fun WaitingContent(state: SearchUiState, content: @Composable (SearchUiState) -> Unit) {
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    AnimatedStateContent(
        state = state,
        key = { it.bodyPhase() },
        transitionSpec = { fadeIn(effects) togetherWith ExitTransition.None },
        label = "search waiting phase",
    ) { _, shownState -> content(shownState) }
}

@Composable
private fun ResultRows(
    entries: List<ResultEntry>,
    listState: LazyListState,
    reverse: Boolean,
    content: @Composable (ResultItem) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().semantics { isTraversalGroup = true },
        state = listState,
        contentPadding = PaddingValues(vertical = Spacing.Small),
        reverseLayout = reverse,
    ) {
        items(entries, key = { it.item.key }, contentType = { it.item::class }) { entry ->
            Box(
                modifier = Modifier
                    .semantics { traversalIndex = entry.order.toFloat() }
                    .then(if (entry.item.isInset) Modifier.padding(horizontal = SearchLayout.Margin) else Modifier),
            ) { content(entry.item) }
        }
    }
}

@Composable
private fun ResultItemContent(
    item: ResultItem,
    onEvent: (SearchEvent) -> Unit,
    compactBanners: Boolean,
    contactPhotoLoader: ContactPhotoLoader?,
    onOpenAppOptions: (AppEntryId) -> Unit,
) {
    when (item) {
        is ResultItem.SourceHeading -> BlockHeading(stringResource(item.source.labelRes()))

        ResultItem.SuggestionsHeading -> BlockHeading(stringResource(R.string.search_suggestions_heading))

        ResultItem.RecentlyInstalledHeading -> BlockHeading(stringResource(R.string.search_recently_installed_heading))

        ResultItem.RecentlyOpenedHeading -> BlockHeading(stringResource(R.string.search_recently_opened_heading))

        is ResultItem.RecentlyOpened -> RecentlyOpenedRow(
            apps = item.apps,
            onOpen = { onEvent(SearchEvent.AppClicked(it)) },
            onOptions = { onOpenAppOptions(it.appId) },
        )

        is ResultItem.Row -> RowContent(item, onEvent, contactPhotoLoader, onOpenAppOptions)

        is ResultItem.ShowAll -> ShowAllRow(item, onEvent)

        is ResultItem.Banner -> BannerCard(
            banner = item.banner,
            blocked = item.blocked,
            compact = compactBanners,
            onConfirm = { onEvent(SearchEvent.BannerConfirmed(item.banner)) },
            onDismiss = { onEvent(SearchEvent.BannerDismissed(item.banner)) },
        )

        ResultItem.Hint -> MessageLine(stringResource(R.string.search_hint_empty))

        ResultItem.LoadingApps -> MessageLine(stringResource(R.string.search_loading_apps))

        is ResultItem.NoResults -> NoResultsMessage(item)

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
private fun RowContent(
    item: ResultItem.Row,
    onEvent: (SearchEvent) -> Unit,
    contactPhotoLoader: ContactPhotoLoader?,
    onOpenAppOptions: (AppEntryId) -> Unit,
) {
    when (val row = item.row) {
        is SearchRow.App -> AppResultRow(
            row = row,
            highlighted = item.highlighted,
            onClick = { onEvent(SearchEvent.AppClicked(row)) },
            onLongClick = { onOpenAppOptions(row.appId) },
        )

        is SearchRow.Contact -> ContactResultRow(
            row = row,
            highlighted = item.highlighted,
            onClick = { onEvent(SearchEvent.ContactClicked(row)) },
            photoLoader = contactPhotoLoader,
            onPhoneAction = { onEvent(SearchEvent.ChipClicked(it)) },
        )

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

        is SearchRow.DateOffset ->
            DateOffsetResultRow(row, item.highlighted, onCopy = { onEvent(SearchEvent.ResultCopied(it)) })

        is SearchRow.TimeZoneDifference ->
            TimeZoneDifferenceResultRow(
                row,
                item.highlighted,
                onCopy = { onEvent(SearchEvent.ResultCopied(it)) },
            )
    }
}

private val ResultItem.isInset: Boolean
    get() = this is ResultItem.Row || this is ResultItem.RecentlyOpened || this is ResultItem.StoreSearch ||
        this is ResultItem.Banner

@Composable
private fun BlockHeading(text: String) {
    SectionHeader(
        text = text,
        backdrop = Backdrop.Surface,
        contentPadding = SearchLayout.HeadingPadding,
        minHeight = Sizes.SectionHeaderCompact,
    )
}

@Composable
private fun ShowAllRow(item: ResultItem.ShowAll, onEvent: (SearchEvent) -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().padding(start = SearchLayout.Margin, end = SearchLayout.Margin),
        contentAlignment = Alignment.CenterStart,
    ) {
        TextButton(
            onClick = { onEvent(SearchEvent.FilterSelected(item.source)) },
            contentPadding = PaddingValues(horizontal = SearchLayout.RowInset),
        ) {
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
            .padding(horizontal = SearchLayout.ContentStart, vertical = Spacing.Small),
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

@Composable
private fun NoResultsMessage(item: ResultItem.NoResults) {
    EmptyState(
        title = stringResource(R.string.search_no_results, item.text),
        message = if (item.showWebHint) stringResource(R.string.search_no_results_hint) else null,
        backdrop = Backdrop.Surface,
        announce = true,
        illustration = Illustration.NothingFound,
    )
}

@PreviewSearchConditions
@Composable
private fun ResultsListPreview() {
    SearchPreviewTheme { ResultsList(state = SearchPreviewData.results, onEvent = {}) }
}

package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import dev.sebesta.dastlauncher.core.designsystem.component.Backdrop
import dev.sebesta.dastlauncher.core.designsystem.component.SectionHeader
import dev.sebesta.dastlauncher.core.designsystem.motion.AnimatedStateContent
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.SearchBody
import dev.sebesta.dastlauncher.feature.search.SearchEvent
import dev.sebesta.dastlauncher.feature.search.SearchUiState
import dev.sebesta.dastlauncher.feature.search.model.FieldPosition
import dev.sebesta.dastlauncher.feature.search.model.SearchRow
import dev.sebesta.dastlauncher.feature.search.preview.PreviewSearchConditions
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewData
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

/**
 * The results. They start next to the field and grow away from it: with the field at the bottom, upwards.
 *
 * @param compactBanners the space is short (the keyboard is up), so a permission card at a large font scale keeps
 * only its title and actions and leaves the room to the results.
 */
private enum class SearchBodyPhase {
    IdleEmpty,
    IdleSuggestions,
    Loading,
    Results,
    NoResults,
}

private fun SearchUiState.bodyPhase(): SearchBodyPhase = when (val current = body) {
    is SearchBody.Idle -> {
        if (current.suggestions.isEmpty()) SearchBodyPhase.IdleEmpty else SearchBodyPhase.IdleSuggestions
    }

    is SearchBody.Results -> {
        if (current.appsLoading && current.blocks.isEmpty()) SearchBodyPhase.Loading else SearchBodyPhase.Results
    }

    SearchBody.NoResults -> SearchBodyPhase.NoResults
}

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
    val reducedMotion = DastTheme.reducedMotion
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val itemEffects = if (reducedMotion) null else effects
    val itemPlacement = if (reducedMotion) null else MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    AnimatedStateContent(
        state = state,
        key = { it.bodyPhase() },
        transitionSpec = { fadeIn(effects) togetherWith fadeOut(effects) },
        modifier = modifier,
        label = "search results phase",
    ) { phase, shownState ->
        val reverse = shownState.fieldPosition == FieldPosition.Bottom
        // The caller's entries belong to the current state; a retained phase state computes its own.
        val shownEntries = if (shownState === state && entries != null) {
            entries
        } else {
            remember(shownState) { shownState.resultEntries(reverse) }
        }
        val phaseListState = if (phase == SearchBodyPhase.Results) listState else rememberLazyListState()
        LazyColumn(
            modifier = Modifier.fillMaxSize().semantics { isTraversalGroup = true },
            state = phaseListState,
            contentPadding = PaddingValues(vertical = Spacing.Small),
            reverseLayout = reverse,
        ) {
            items(shownEntries, key = { it.item.key }, contentType = { it.item::class }) { entry ->
                Box(
                    modifier = Modifier
                        .animateItem(
                            fadeInSpec = itemEffects,
                            placementSpec = itemPlacement,
                            fadeOutSpec = itemEffects,
                        )
                        .semantics { traversalIndex = entry.order.toFloat() }
                        .then(if (entry.item.isInset) Modifier.padding(horizontal = SearchLayout.Margin) else Modifier),
                ) {
                    ResultItemContent(
                        item = entry.item,
                        onEvent = onEvent,
                        compactBanners = compactBanners,
                        contactPhotoLoader = contactPhotoLoader,
                        onOpenAppOptions = onOpenAppOptions,
                    )
                }
            }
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

        is ResultItem.NoResults -> NoResultsMessage(item.text)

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

/** Rows, the store row and cards keep the field's 16 dp margin; headings and messages pad themselves to 24 dp. */
private val ResultItem.isInset: Boolean
    get() = this is ResultItem.Row || this is ResultItem.StoreSearch || this is ResultItem.Banner

/** A block's name: compact, on the rows' content axis, with a little air before the block it names. */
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
        // The button's own inset puts its label on the content axis, under the icons of the rows.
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

/**
 * Nothing matched: start-aligned on the content axis like every other line of the results, not a centred empty
 * state (polish audit S4). Enter still searches the web through the highlighted engine chip.
 *
 * The line is a polite live region so a screen reader says it when typing turns the results into none; the hint
 * below stays out of it, or the announcement would repeat the whole privacy note on every keystroke.
 */
@Composable
private fun NoResultsMessage(text: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SearchLayout.ContentStart, vertical = Spacing.Large),
        verticalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
    ) {
        Text(
            text = stringResource(R.string.search_no_results, text),
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = stringResource(R.string.search_no_results_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@PreviewSearchConditions
@Composable
private fun ResultsListPreview() {
    SearchPreviewTheme { ResultsList(state = SearchPreviewData.results, onEvent = {}) }
}

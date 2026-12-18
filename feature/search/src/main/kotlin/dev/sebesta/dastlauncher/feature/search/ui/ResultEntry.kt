package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.feature.search.SearchBody
import dev.sebesta.dastlauncher.feature.search.SearchUiState
import dev.sebesta.dastlauncher.feature.search.model.SearchBlock

/** An item and its place in the reading order, which is the same whichever way the list is drawn. */
@Immutable
internal data class ResultEntry(val order: Int, val item: ResultItem)

/**
 * The list's items, nearest the field first. The reading order is field, chips, results best first and then the filters
 * (section 5). With the field at the bottom the list is drawn upwards, so a block's heading comes last in the list to
 * sit above its rows; [ResultEntry.order] keeps it first for TalkBack.
 */
internal fun SearchUiState.resultEntries(reverse: Boolean): List<ResultEntry> {
    var order = 0
    val grouped = groups().flatMap { group ->
        val entries = group.map { ResultEntry(order++, it) }
        val heading = entries.firstOrNull()?.takeIf { it.item.isHeading() }
        if (reverse && heading != null) entries.drop(1) + heading else entries
    }
    val results = body as? SearchBody.Results
    val filters = if (results != null &&
        filters.isNotEmpty()
    ) {
        listOf(ResultItem.Filters(filters, selectedFilter))
    } else {
        emptyList()
    }
    return grouped + filters.map { ResultEntry(order++, it) }
}

private fun ResultItem.isHeading() = this is ResultItem.SourceHeading || this is ResultItem.SuggestionsHeading

private fun SearchUiState.groups(): List<List<ResultItem>> = when (val body = body) {
    is SearchBody.Idle ->
        if (body.suggestions.isEmpty()) {
            listOf(listOf(ResultItem.Hint))
        } else {
            listOf(
                listOf(ResultItem.SuggestionsHeading) + body.suggestions.map {
                    ResultItem.Row(it, highlighted = false)
                },
            )
        }

    SearchBody.NoResults -> listOf(listOf(ResultItem.NoResults(text))) + storeGroup()

    is SearchBody.Results ->
        listOfNotNull(ResultItem.LoadingApps.takeIf { body.appsLoading }?.let(::listOf)) +
            body.blocks.map { block -> block.items(bestMatchKey, permissionBlocked) } + storeGroup()
}

private fun SearchBlock.items(bestMatchKey: String?, permissionBlocked: Boolean): List<ResultItem> = when (this) {
    is SearchBlock.Banner -> listOf(ResultItem.Banner(banner, permissionBlocked && banner.permission != null))

    is SearchBlock.Rows ->
        listOf(ResultItem.SourceHeading(source)) +
            rows.map { ResultItem.Row(it, highlighted = it.key == bestMatchKey) } +
            listOfNotNull(ResultItem.ShowAll(source, hiddenCount).takeIf { hiddenCount > 0 })
}

/** The app-store row ends the results; it is hidden while no store can take the search (rule 66). */
private fun SearchUiState.storeGroup(): List<List<ResultItem>> =
    store?.let { listOf(listOf(ResultItem.StoreSearch(text.trim(), it))) }.orEmpty()

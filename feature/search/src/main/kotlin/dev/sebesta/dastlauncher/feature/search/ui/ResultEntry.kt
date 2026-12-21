package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.feature.search.SearchBody
import dev.sebesta.dastlauncher.feature.search.SearchUiState
import dev.sebesta.dastlauncher.feature.search.model.SearchBlock

@Immutable
internal data class ResultEntry(val order: Int, val item: ResultItem)

internal fun SearchUiState.resultEntries(reverse: Boolean): List<ResultEntry> {
    var order = 0
    val grouped = groups().withoutRepeatedKeys().flatMap { group ->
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

private fun List<List<ResultItem>>.withoutRepeatedKeys(): List<List<ResultItem>> {
    val seen = HashSet<String>()
    return map { group -> group.filter { seen.add(it.key) } }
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

private fun SearchUiState.storeGroup(): List<List<ResultItem>> =
    store?.let { listOf(listOf(ResultItem.StoreSearch(text.trim(), it))) }.orEmpty()

package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.feature.search.SearchBody
import dev.sebesta.dastlauncher.feature.search.SearchUiState
import dev.sebesta.dastlauncher.feature.search.model.ActionChip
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
    val filters = if (body !is SearchBody.Idle && (filters.size > 1 || selectedFilter != null)) {
        listOf(ResultItem.Filters(filters, selectedFilter))
    } else {
        emptyList()
    }
    if (body is SearchBody.NoResults && selectedFilter != null) {
        return (filters + grouped.map { it.item }).mapIndexed { index, item -> ResultEntry(index, item) }
    }
    return grouped + filters.map { ResultEntry(order++, it) }
}

private fun List<List<ResultItem>>.withoutRepeatedKeys(): List<List<ResultItem>> {
    val seen = HashSet<String>()
    return map { group -> group.filter { seen.add(it.key) } }
}

private fun ResultItem.isHeading() = this is ResultItem.SourceHeading ||
    this is ResultItem.SuggestionsHeading ||
    this is ResultItem.RecentlyInstalledHeading ||
    this is ResultItem.RecentlyOpenedHeading

private fun SearchUiState.groups(): List<List<ResultItem>> = when (val body = body) {
    is SearchBody.Idle -> body.idleGroups()

    SearchBody.NoResults -> {
        val showWebHint = chips.any { it is ActionChip.Web && it.key == bestMatchKey }
        listOf(listOf(ResultItem.NoResults(text, showWebHint))) + storeGroup()
    }

    is SearchBody.Results ->
        listOfNotNull(ResultItem.LoadingApps.takeIf { body.appsLoading }?.let(::listOf)) +
            body.blocks.map { block -> block.items(bestMatchKey, permissionBlocked) } + storeGroup()
}

private fun SearchBody.Idle.idleGroups(): List<List<ResultItem>> {
    if (isEmpty) return listOf(listOf(ResultItem.Hint))
    val opened = recentlyOpened.takeIf { it.isNotEmpty() }?.let { apps ->
        listOf(ResultItem.RecentlyOpenedHeading, ResultItem.RecentlyOpened(apps))
    }
    val installed = recentlyInstalled.takeIf { it.isNotEmpty() }?.let { rows ->
        listOf(ResultItem.RecentlyInstalledHeading) + rows.map {
            ResultItem.Row(it, highlighted = false, keyPrefix = "$RECENTLY_INSTALLED_KEY_PREFIX:")
        }
    }
    val suggested = suggestions.takeIf { it.isNotEmpty() }?.let { rows ->
        listOf(ResultItem.SuggestionsHeading) + rows.map { ResultItem.Row(it, highlighted = false) }
    }
    return listOfNotNull(opened, installed, suggested)
}

private fun SearchBlock.items(bestMatchKey: String?, permissionBlocked: Boolean): List<ResultItem> = when (this) {
    is SearchBlock.Banner -> listOf(ResultItem.Banner(banner, permissionBlocked && banner.permission != null))

    is SearchBlock.Rows ->
        listOfNotNull(ResultItem.SourceHeading(source).takeIf { source != SearchSource.Tools }) +
            rows.map { ResultItem.Row(it, highlighted = it.key == bestMatchKey) } +
            listOfNotNull(ResultItem.ShowAll(source, hiddenCount).takeIf { hiddenCount > 0 })
}

private fun SearchUiState.storeGroup(): List<List<ResultItem>> =
    store?.let { listOf(listOf(ResultItem.StoreSearch(text.trim(), it))) }.orEmpty()

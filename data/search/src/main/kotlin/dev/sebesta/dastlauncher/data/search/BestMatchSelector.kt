package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.search.match.MatchTier

internal object BestMatchSelector {
    fun select(rows: Map<SearchSource, List<SearchResult>>, leadersOnly: Boolean): SearchResult? {
        val leader = leader(rows)
        return if (leader != null || leadersOnly) leader else follower(rows)
    }

    private fun leader(rows: Map<SearchSource, List<SearchResult>>): SearchResult? =
        rows.first(SearchSource.Commands)?.takeIf { it is CommandResult && it.exact }
            ?: rows.first(SearchSource.Tools)?.takeIf { it is ToolResult && it.leads }
            ?: rows.first(SearchSource.Apps)?.takeIf { it is EntryResult && it.match.tier != MatchTier.Typo }

    private fun follower(rows: Map<SearchSource, List<SearchResult>>): SearchResult? =
        rows.first(SearchSource.Tools)
            ?: rows.strong(SearchSource.Shortcuts)
            ?: rows.strong(SearchSource.Settings)
            ?: rows.first(SearchSource.TypedValues)
            ?: rows.strong(SearchSource.Contacts)
            ?: rows.strong(SearchSource.Calendar)
            ?: rows.strong(SearchSource.Files)
            ?: rows.first(SearchSource.Apps)
            ?: WEAK_ORDER.firstNotNullOfOrNull { rows.first(it) }
            ?: rows.first(SearchSource.Web)

    private val WEAK_ORDER = listOf(
        SearchSource.Shortcuts,
        SearchSource.Settings,
        SearchSource.Contacts,
        SearchSource.Calendar,
        SearchSource.Files,
    )
}

private fun Map<SearchSource, List<SearchResult>>.first(source: SearchSource): SearchResult? =
    this[source]?.firstOrNull()

private fun Map<SearchSource, List<SearchResult>>.strong(source: SearchSource): SearchResult? =
    first(source)?.takeIf { it is EntryResult && it.isStrong }

package dev.sebesta.dastlauncher.data.search

/** Enter's choice: the first candidate that exists in the list of rule 29. */
internal object BestMatchSelector {
    /** @param instantOnly decide from instant sources only, which is possible for candidates (a) to (e). */
    fun select(rows: Map<SearchSource, List<SearchResult>>, instantOnly: Boolean): SearchResult? {
        val instant = instantChoice(rows)
        return if (instant != null || instantOnly) instant else deferredChoice(rows)
    }

    private fun instantChoice(rows: Map<SearchSource, List<SearchResult>>): SearchResult? =
        rows.first(SearchSource.Commands)?.takeIf { it is CommandResult && it.exact }
            ?: rows.strong(SearchSource.Apps)
            ?: rows.first(SearchSource.Tools)
            ?: rows.strong(SearchSource.Shortcuts)
            ?: rows.strong(SearchSource.Settings)
            ?: rows.first(SearchSource.TypedValues)

    private fun deferredChoice(rows: Map<SearchSource, List<SearchResult>>): SearchResult? =
        rows.strong(SearchSource.Contacts)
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

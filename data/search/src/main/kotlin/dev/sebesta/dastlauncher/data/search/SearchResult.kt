package dev.sebesta.dastlauncher.data.search

/** One row or chip of a search. */
sealed interface SearchResult {
    val source: SearchSource

    /** Identifies the row within its source, for keys in a list and for opening it. */
    val id: String
}

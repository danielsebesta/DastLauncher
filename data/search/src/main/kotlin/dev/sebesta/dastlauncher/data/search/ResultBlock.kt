package dev.sebesta.dastlauncher.data.search

/** One source's group of rows. [results] are all of them; the list shows [shown] until "Show all" (rule 10). */
data class ResultBlock(val source: SearchSource, val results: List<SearchResult>) {
    val shown: List<SearchResult> get() = results.take(source.blockCap ?: results.size)

    val hiddenCount: Int get() = results.size - shown.size
}

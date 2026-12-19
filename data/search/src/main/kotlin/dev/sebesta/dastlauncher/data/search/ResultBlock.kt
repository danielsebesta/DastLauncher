package dev.sebesta.dastlauncher.data.search

data class ResultBlock(val source: SearchSource, val results: List<SearchResult>) {
    val shown: List<SearchResult> get() = results.take(source.blockCap ?: results.size)

    val hiddenCount: Int get() = results.size - shown.size
}

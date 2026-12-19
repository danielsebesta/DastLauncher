package dev.sebesta.dastlauncher.data.search

data class SearchResponse(
    val text: String,
    val blocks: List<ResultBlock>,
    val chips: List<SearchResult>,
    val bestMatch: SearchResult?,
    val isBestMatchFinal: Boolean,
    val isComplete: Boolean,
)

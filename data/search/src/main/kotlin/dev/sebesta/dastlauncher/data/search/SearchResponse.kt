package dev.sebesta.dastlauncher.data.search

/**
 * What one run of a search has found so far.
 *
 * @property blocks the non-empty blocks in their fixed order, nearest the field first
 * @property chips typed-value chips first, then one chip per web engine
 * @property bestMatch what Enter opens; null while [isBestMatchFinal] is false, and also when nothing can be opened
 * @property isBestMatchFinal whether the best match is decided; it never changes afterwards for this text (rule 30)
 * @property isComplete whether every source has answered, failed or timed out
 */
data class SearchResponse(
    val text: String,
    val blocks: List<ResultBlock>,
    val chips: List<SearchResult>,
    val bestMatch: SearchResult?,
    val isBestMatchFinal: Boolean,
    val isComplete: Boolean,
)

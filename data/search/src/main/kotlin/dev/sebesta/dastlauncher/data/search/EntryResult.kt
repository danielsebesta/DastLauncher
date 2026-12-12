package dev.sebesta.dastlauncher.data.search

import dev.sebesta.dastlauncher.data.search.match.FieldMatch

/** A matched [SearchEntry]. [usageLevel] is the level the ranking used. */
data class EntryResult(
    val entry: SearchEntry,
    val match: FieldMatch,
    val usageLevel: Int,
) : SearchResult {
    override val source: SearchSource get() = entry.source
    override val id: String get() = entry.id

    val isStrong: Boolean get() = match.tier.isStrong
}

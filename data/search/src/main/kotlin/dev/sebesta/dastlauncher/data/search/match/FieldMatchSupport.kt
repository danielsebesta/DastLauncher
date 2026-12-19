package dev.sebesta.dastlauncher.data.search.match

import dev.sebesta.dastlauncher.data.search.normalize.NameForm

internal fun NameForm.rangesOf(spans: List<IntRange>): List<MatchRange> {
    if (!hasSourceOffsets) return emptyList()
    val ranges = ArrayList<MatchRange>(spans.size)
    for (span in spans) {
        if (span.isEmpty()) continue
        val range = MatchRange(sourceStartAt(span.first), sourceEndAt(span.last))
        val previous = ranges.lastOrNull()
        if (previous != null && previous.end >= range.start) {
            ranges[ranges.lastIndex] = MatchRange(previous.start, maxOf(previous.end, range.end))
        } else {
            ranges += range
        }
    }
    return ranges
}

internal fun FieldMatch.isBetterThan(other: FieldMatch): Boolean = when {
    tier != other.tier -> tier < other.tier
    distance != other.distance -> distance < other.distance
    word != other.word -> word < other.word
    else -> character < other.character
}

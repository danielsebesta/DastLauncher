package dev.sebesta.dastlauncher.data.search.match

import dev.sebesta.dastlauncher.data.search.normalize.NameForm

/** The source ranges that [spans] (compact indices) cover in this reading of a name, merged where they touch. */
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

/** Better tier first, then fewer edits, then an earlier word, then an earlier character. */
internal fun FieldMatch.isBetterThan(other: FieldMatch): Boolean = when {
    tier != other.tier -> tier < other.tier
    distance != other.distance -> distance < other.distance
    word != other.word -> word < other.word
    else -> character < other.character
}

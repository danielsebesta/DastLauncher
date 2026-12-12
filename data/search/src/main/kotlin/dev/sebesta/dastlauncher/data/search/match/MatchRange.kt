package dev.sebesta.dastlauncher.data.search.match

/** A stretch of the matched text to highlight: [start] inclusive, [end] exclusive, in UTF-16 units. */
data class MatchRange(val start: Int, val end: Int)

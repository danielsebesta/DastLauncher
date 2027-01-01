package dev.sebesta.dastlauncher.data.search.match

internal fun FieldMatch.isBetterThan(other: FieldMatch): Boolean = when {
    tier != other.tier -> tier < other.tier
    distance != other.distance -> distance < other.distance
    word != other.word -> word < other.word
    else -> character < other.character
}

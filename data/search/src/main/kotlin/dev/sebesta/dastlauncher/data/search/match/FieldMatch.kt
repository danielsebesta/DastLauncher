package dev.sebesta.dastlauncher.data.search.match

/**
 * The best match an item reached. [fieldIndex] is the position of the matching text among the item's fields (the
 * title is field 0); [ranges] lie in that text and are empty when no counterpart exists, as for a match on a
 * transliteration. [word] and [character] are the position of the match, for ordering, and [distance] is how many
 * edits a [MatchTier.Typo] match needed; fewer is a better match.
 */
data class FieldMatch(
    val tier: MatchTier,
    val role: FieldRole,
    val fieldIndex: Int,
    val word: Int,
    val character: Int,
    val ranges: List<MatchRange>,
    val distance: Int = 0,
)

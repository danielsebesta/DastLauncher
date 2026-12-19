package dev.sebesta.dastlauncher.data.search.match

data class FieldMatch(
    val tier: MatchTier,
    val role: FieldRole,
    val fieldIndex: Int,
    val word: Int,
    val character: Int,
    val ranges: List<MatchRange>,
    val distance: Int = 0,
)

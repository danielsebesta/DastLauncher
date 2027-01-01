package dev.sebesta.dastlauncher.data.search.match

data class FieldMatch(
    val tier: MatchTier,
    val role: FieldRole,
    val word: Int,
    val character: Int,
    val distance: Int = 0,
)

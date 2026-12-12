package dev.sebesta.dastlauncher.data.search.match

/**
 * How well text matches a name (rule 2.4). T1 to T4 are strong, T5 to T7 weak. [rankStep] is the tier step of rule 25:
 * one tier is worth one usage level.
 */
enum class MatchTier(val isStrong: Boolean, val rankStep: Int) {
    Exact(isStrong = true, rankStep = 0),
    Prefix(isStrong = true, rankStep = 0),
    WordStart(isStrong = true, rankStep = 1),
    Initials(isStrong = true, rankStep = 2),
    Substring(isStrong = false, rankStep = 0),
    LettersInOrder(isStrong = false, rankStep = 1),
    PackageName(isStrong = false, rankStep = 2),
}

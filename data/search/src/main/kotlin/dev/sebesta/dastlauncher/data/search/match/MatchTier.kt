package dev.sebesta.dastlauncher.data.search.match

enum class MatchTier(val isStrong: Boolean, val rankStep: Int) {
    Exact(isStrong = true, rankStep = 0),
    Prefix(isStrong = true, rankStep = 0),
    WordStart(isStrong = true, rankStep = 1),
    Initials(isStrong = true, rankStep = 2),

    Glob(isStrong = true, rankStep = 2),
    Substring(isStrong = false, rankStep = 0),
    LettersInOrder(isStrong = false, rankStep = 1),
    PackageName(isStrong = false, rankStep = 2),
    Typo(isStrong = false, rankStep = 3),
}

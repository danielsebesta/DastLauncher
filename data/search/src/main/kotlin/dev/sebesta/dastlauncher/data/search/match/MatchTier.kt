package dev.sebesta.dastlauncher.data.search.match

enum class MatchTier(val isStrong: Boolean) {
    Exact(isStrong = true),
    Prefix(isStrong = true),
    WordStart(isStrong = true),
    Initials(isStrong = true),

    Glob(isStrong = true),
    Substring(isStrong = false),
    LettersInOrder(isStrong = false),
    PackageName(isStrong = false),
    Typo(isStrong = false),
}

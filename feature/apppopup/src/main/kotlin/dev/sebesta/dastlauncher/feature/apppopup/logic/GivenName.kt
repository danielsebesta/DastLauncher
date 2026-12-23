package dev.sebesta.dastlauncher.feature.apppopup.logic

internal fun givenName(name: String): String {
    val first = name.trim().substringBefore(' ')
    return if (first.length > 1 && first.all { it.isLetter() || it in NAME_SIGNS }) first else name.trim()
}

private const val NAME_SIGNS = "-'"

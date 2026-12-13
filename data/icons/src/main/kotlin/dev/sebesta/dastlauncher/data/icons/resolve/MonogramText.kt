package dev.sebesta.dastlauncher.data.icons.resolve

/** Uppercase letters only, at most two graphemes, for [PerAppIconChoice.Monogram]. */
internal fun String.normalizedMonogram(): String? {
    val trimmed = trim()
    if (trimmed.isEmpty() || trimmed.length > 2) return null
    val upper = trimmed.uppercase()
    if (upper.any { !it.isLetter() }) return null
    return upper
}

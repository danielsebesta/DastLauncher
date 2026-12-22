package dev.sebesta.dastlauncher.data.icons.resolve

import java.util.Locale

internal fun String.normalizedMonogram(locale: Locale = Locale.getDefault()): String? {
    val trimmed = trim()
    if (trimmed.isEmpty() || trimmed.length > 2) return null
    val upper = trimmed.uppercase(locale)
    if (upper.any { !it.isLetter() }) return null
    return upper
}

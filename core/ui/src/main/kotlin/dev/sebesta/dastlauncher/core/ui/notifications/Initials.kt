package dev.sebesta.dastlauncher.core.ui.notifications

import java.util.Locale

internal fun initialsOf(name: String, locale: Locale): String {
    val letters = name.split(WHITESPACE).mapNotNull { word ->
        word.codePoints().toArray().firstOrNull(Character::isLetterOrDigit)?.let { String(Character.toChars(it)) }
    }
    return listOfNotNull(letters.firstOrNull(), letters.drop(1).lastOrNull()).joinToString("").uppercase(locale)
}

private val WHITESPACE = Regex("\\s+")

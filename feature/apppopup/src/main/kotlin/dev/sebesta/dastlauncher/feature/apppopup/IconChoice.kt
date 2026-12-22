package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable
import java.util.Locale

@Immutable
sealed interface IconChoice {
    data object System : IconChoice

    data class Pack(
        val packageName: String,
        val drawableName: String,
        val themed: Boolean,
    ) : IconChoice

    data class Symbol(val name: String) : IconChoice

    data class Monogram(val text: String) : IconChoice
}

private const val MONOGRAM_MAX_CHARS = 2

fun String.asMonogram(): String? {
    val trimmed = trim()
    if (trimmed.isEmpty() || trimmed.length > MONOGRAM_MAX_CHARS) return null
    if (trimmed.any { !it.isLetter() }) return null
    return trimmed.uppercase(Locale.getDefault())
}

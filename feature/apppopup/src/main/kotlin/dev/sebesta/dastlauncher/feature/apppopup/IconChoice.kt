package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

/**
 * What the icon picker saved. The host turns this into the stored per-app choice.
 * [System] clears the stored choice so resolution follows the usual pack and platform rules.
 */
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

/** One or two letters, the only monogram the icon resolver keeps. */
fun String.asMonogram(): String? {
    val trimmed = trim()
    if (trimmed.isEmpty() || trimmed.length > MONOGRAM_MAX_CHARS) return null
    if (trimmed.any { !it.isLetter() }) return null
    return trimmed.uppercase()
}

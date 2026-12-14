package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

/**
 * Which row of the icon picker is the entry's current choice.
 * [Unlisted] is a stored choice the picker does not offer.
 */
@Immutable
sealed interface IconSelection {
    data object System : IconSelection

    data object Unlisted : IconSelection

    data class Pack(val packageName: String) : IconSelection

    data class Symbol(val name: String) : IconSelection

    data class Monogram(val text: String) : IconSelection
}

package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

@Immutable
sealed interface IconSelection {
    data object System : IconSelection

    data object Unlisted : IconSelection

    data class Pack(val packageName: String) : IconSelection

    data class Symbol(val name: String) : IconSelection

    data class Monogram(val text: String) : IconSelection
}

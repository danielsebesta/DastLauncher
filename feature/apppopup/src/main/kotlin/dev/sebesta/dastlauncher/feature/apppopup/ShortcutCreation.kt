package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

/** A screen the app offers for creating a shortcut, such as a direct dial. */
@Immutable
data class ShortcutCreation(
    val id: String,
    val label: String,
)

package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

@Immutable
data class SheetCapabilities(
    val folders: Boolean = true,
    val pinShortcuts: Boolean = true,
    val changeIcon: Boolean = true,
)

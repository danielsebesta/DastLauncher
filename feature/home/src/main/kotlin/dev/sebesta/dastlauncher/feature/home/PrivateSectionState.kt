package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.Immutable

@Immutable
data class PrivateSectionState(
    val expanded: Boolean = true,
    val offersSettings: Boolean = false,
)

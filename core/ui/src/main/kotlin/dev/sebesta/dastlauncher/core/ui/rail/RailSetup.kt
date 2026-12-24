package dev.sebesta.dastlauncher.core.ui.rail

import androidx.compose.runtime.Immutable

@Immutable
data class RailSetup(
    val entries: List<RailEntry>,
    val layout: RailLayout,
    val ticks: Boolean = true,
)

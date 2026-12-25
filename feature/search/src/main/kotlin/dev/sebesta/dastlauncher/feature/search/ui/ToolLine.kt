package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.runtime.Immutable

@Immutable
internal data class ToolLine(
    val text: String,
    val description: String,
    val copied: String?,
    val copiedInFull: String? = null,
    val label: String? = null,
)

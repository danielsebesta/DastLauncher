package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

@Immutable
data class FolderSummary(
    val id: String,
    val name: String,
    val containsTarget: Boolean,
)

package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

/** A folder in the picker. [containsTarget] is true when the sheet's subject is already a member. */
@Immutable
data class FolderSummary(
    val id: String,
    val name: String,
    val containsTarget: Boolean,
)

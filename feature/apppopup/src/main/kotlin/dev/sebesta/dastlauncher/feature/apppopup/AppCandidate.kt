package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.ProfileKind

/** An app the user can add to the folder being edited. Private apps are not members. */
@Immutable
data class AppCandidate(
    val id: String,
    val name: String,
    val profile: ProfileKind,
    val profileLabel: String? = null,
    val selected: Boolean,
)

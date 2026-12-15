package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.feature.home.WorkApps

/** What follows the last section of the list: the "Work apps" row and the private space, each only when present. */
@Immutable
internal data class ProfileRows(
    val workApps: WorkApps? = null,
    val privateSpace: PrivateSpace? = null,
    val privateExpanded: Boolean = true,
    val privateOffersSettings: Boolean = false,
    val onWorkPausedChange: (Boolean) -> Unit = {},
    val onPrivateLockChange: (Boolean) -> Unit = {},
    val onPrivateExpandedChange: (Boolean) -> Unit = {},
    val onPrivateInstallApps: () -> Unit = {},
    val onPrivateSettings: () -> Unit = {},
)

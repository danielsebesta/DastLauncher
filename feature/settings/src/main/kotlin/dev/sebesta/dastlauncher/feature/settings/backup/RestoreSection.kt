package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.data.backup.BackupSection

/**
 * One section of the confirmation: the box the user can clear, and how many items the file would change
 * (settings spec rule 56).
 */
@Immutable
internal data class RestoreSection(
    val section: BackupSection,
    val changedCount: Int,
    val isSelected: Boolean,
)

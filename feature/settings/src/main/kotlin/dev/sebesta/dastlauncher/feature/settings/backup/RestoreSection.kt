package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.data.backup.BackupSection

@Immutable
internal data class RestoreSection(
    val section: BackupSection,
    val changedCount: Int,
    val isSelected: Boolean,
)

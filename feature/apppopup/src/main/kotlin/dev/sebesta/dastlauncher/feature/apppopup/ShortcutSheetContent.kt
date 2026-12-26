package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.ProfileKind

@Immutable
data class ShortcutSheetContent(
    val shortcutId: String,
    val shownName: String,
    val systemLabel: String,
    val appName: String,
    val appEntryId: String,
    val profile: ProfileKind,
    val profileLabel: String? = null,
    val hasCustomIcon: Boolean = false,
    val folders: List<FolderSummary> = emptyList(),
    val isFavourite: Boolean = false,
    val isListed: Boolean = false,
    val canOpenOwnerSheet: Boolean = appEntryId.isNotBlank(),
    val originFolderId: String? = null,
    val iconPicker: IconPickerModel = IconPickerModel(),
)

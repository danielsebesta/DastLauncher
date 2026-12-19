package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

@Immutable
data class FolderSheetContent(
    val folderId: String,
    val name: String,
    val members: List<FolderMember> = emptyList(),
    val candidates: List<AppCandidate> = emptyList(),
    val child: MemberSheet? = null,
    val hasWidget: Boolean = false,
    val canAddWidget: Boolean = false,
)

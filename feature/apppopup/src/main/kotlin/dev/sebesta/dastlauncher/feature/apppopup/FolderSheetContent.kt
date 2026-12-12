package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

/**
 * A folder sheet.
 *
 * [child] is the member sheet opened on top. Folders are not members and are not nested.
 */
@Immutable
data class FolderSheetContent(
    val folderId: String,
    val name: String,
    val members: List<FolderMember> = emptyList(),
    val candidates: List<AppCandidate> = emptyList(),
    val child: MemberSheet? = null,
)

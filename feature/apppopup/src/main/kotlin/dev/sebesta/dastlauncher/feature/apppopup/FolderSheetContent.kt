package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

/**
 * A folder sheet.
 *
 * [child] is the member sheet opened on top. Folders are not members and are not nested.
 *
 * @property hasWidget true when the user has added the one widget this sheet can hold (parity W8).
 * @property canAddWidget true when the host has widget providers to offer, so the "Add widget" row shows.
 */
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

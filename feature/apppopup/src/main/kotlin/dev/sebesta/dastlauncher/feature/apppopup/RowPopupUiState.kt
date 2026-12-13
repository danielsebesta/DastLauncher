package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.ThumbSide

/**
 * What the row popup draws.
 *
 * [content] is the same entry model the app sheet uses, so the header, state line and shortcut block cannot differ
 * between the two. [notifications] is empty while the source has nothing, and the block is then left out.
 */
@Immutable
data class RowPopupUiState(
    val content: AppSheetContent,
    val anchor: RowAnchor,
    val notifications: List<RowNotification> = emptyList(),
    val thumbSide: ThumbSide = ThumbSide.Right,
    val fold: FoldSpan? = null,
    val notice: PopupNotice? = null,
) {
    /** Prints counts only: the entry may be a Private Space app and the cards hold notification text. */
    override fun toString(): String = "RowPopupUiState(notifications=${notifications.size}, notice=$notice)"
}

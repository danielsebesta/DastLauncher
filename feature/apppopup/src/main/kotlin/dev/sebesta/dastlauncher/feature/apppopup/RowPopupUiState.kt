package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.ThumbSide

@Immutable
data class RowPopupUiState(
    val content: AppSheetContent,
    val anchor: RowAnchor,
    val notifications: List<RowNotification> = emptyList(),
    val thumbSide: ThumbSide = ThumbSide.Right,
    val fold: FoldSpan? = null,
    val notice: PopupNotice? = null,
    val outOfNotifications: Boolean = false,
    val reading: Boolean = false,
    val overCard: Boolean = false,
) {
    override fun toString(): String = "RowPopupUiState(notifications=${notifications.size}, notice=$notice)"
}

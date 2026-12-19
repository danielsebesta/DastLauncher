package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.ThumbSide

@Immutable
data class AppPopupUiState(
    val page: PopupPage,
    val thumbSide: ThumbSide = ThumbSide.Right,
    val fold: FoldSpan? = null,
    val notice: PopupNotice? = null,
)

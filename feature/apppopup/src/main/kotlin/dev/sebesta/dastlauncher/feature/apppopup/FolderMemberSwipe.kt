package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.core.model.ThumbSide

@Immutable
data class FolderMemberSwipe(
    val popupActionLabel: String,
    val thumbSide: ThumbSide,
    val towardThumb: Boolean = true,
    val towardOther: Boolean = true,
)

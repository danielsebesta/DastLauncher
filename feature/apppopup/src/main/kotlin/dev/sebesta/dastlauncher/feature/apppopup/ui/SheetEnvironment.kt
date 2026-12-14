package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.ui.graphics.ImageBitmap
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.apppopup.FoldSpan
import dev.sebesta.dastlauncher.feature.apppopup.PopupNotice

internal data class SheetEnvironment(
    val thumbSide: ThumbSide,
    val fold: FoldSpan? = null,
    val notice: PopupNotice? = null,
    val loadShortcutIcon: (suspend (shortcutId: String, sizePx: Int) -> ImageBitmap?)? = null,
)

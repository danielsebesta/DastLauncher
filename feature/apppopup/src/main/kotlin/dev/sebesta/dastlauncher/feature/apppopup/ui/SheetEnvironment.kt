package dev.sebesta.dastlauncher.feature.apppopup.ui

import dev.sebesta.dastlauncher.feature.apppopup.FoldSpan
import dev.sebesta.dastlauncher.feature.apppopup.PopupNotice
import dev.sebesta.dastlauncher.feature.apppopup.ThumbSide

internal data class SheetEnvironment(
    val thumbSide: ThumbSide,
    val fold: FoldSpan? = null,
    val notice: PopupNotice? = null,
)

package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.ui.graphics.vector.ImageVector
import dev.sebesta.dastlauncher.feature.apppopup.logic.SheetAction

internal data class ActionItem(
    val action: SheetAction,
    val label: String,
    val icon: ImageVector,
)

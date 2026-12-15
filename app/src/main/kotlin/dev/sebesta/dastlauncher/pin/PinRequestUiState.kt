package dev.sebesta.dastlauncher.pin

import androidx.compose.ui.graphics.ImageBitmap
import dev.sebesta.dastlauncher.data.shortcuts.PinSheet

/**
 * The pin confirmation: the sheet the session asks about, the icon loaded for it, and whether the screen has its
 * answer. The label and the requesting app's name stay in memory and never reach a log; [PinSheet] keeps them out
 * of its `toString()`.
 */
data class PinRequestUiState(
    val sheet: PinSheet? = null,
    val icon: ImageBitmap? = null,
    val isDone: Boolean = false,
)

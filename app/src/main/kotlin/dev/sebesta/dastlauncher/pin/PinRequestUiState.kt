package dev.sebesta.dastlauncher.pin

import androidx.compose.ui.graphics.ImageBitmap
import dev.sebesta.dastlauncher.data.shortcuts.PinSheet

data class PinRequestUiState(
    val sheet: PinSheet? = null,
    val icon: ImageBitmap? = null,
    val configureAppWidgetId: Int? = null,
    val isDone: Boolean = false,
)

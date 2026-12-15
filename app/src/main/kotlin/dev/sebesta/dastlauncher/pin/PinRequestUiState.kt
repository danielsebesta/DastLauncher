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
    /**
     * The widget id whose provider must be configured before the pinned widget can be placed (widgets spec rule 21),
     * or null. Set once the user accepts a widget that needs it; the screen opens the provider's configure screen.
     */
    val configureAppWidgetId: Int? = null,
    val isDone: Boolean = false,
)

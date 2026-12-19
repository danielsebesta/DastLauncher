package dev.sebesta.dastlauncher.feature.widgets.ui

import androidx.compose.ui.geometry.Rect
import dev.sebesta.dastlauncher.data.widgets.WidgetHeightBounds

/**
 * Callbacks and resize state passed to [HomeInlineWidgetsSlot].
 */
internal class HomeInlineSlotActions(
    val onOptions: (String) -> Unit,
    val onReplace: (String) -> Unit,
    val onRemove: (String) -> Unit,
    val onReplaceClock: ((String, Boolean) -> Unit)? = null,
    val onFillScreen: ((String, Boolean) -> Unit)? = null,
    val onAddAnother: (() -> Unit)? = null,
    val onMoveUp: (String) -> Unit = {},
    val onMoveDown: (String) -> Unit = {},
    val onAddToStack: ((String) -> Unit)? = null,
    val onRemoveFromStack: ((String) -> Unit)? = null,
    val onStackPageSelected: ((String, Int) -> Unit)? = null,
    val resizingUuid: String? = null,
    val resizeBounds: WidgetHeightBounds? = null,
    val onResizeHeight: (Int) -> Unit = {},
    val onResizeEnd: () -> Unit = {},
    /** Where the open resize frame is in the window, or null when it closes, so home leaves its touches alone. */
    val onEditorBounds: (Rect?) -> Unit = {},
)

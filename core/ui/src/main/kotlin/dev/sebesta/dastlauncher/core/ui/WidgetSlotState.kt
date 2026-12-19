package dev.sebesta.dastlauncher.core.ui

import androidx.compose.runtime.Stable
import androidx.compose.ui.geometry.Rect

@Stable
class WidgetSlotState {
    var bounds: Rect? = null

    var editorBounds: Rect? = null

    var onLongPress: (() -> Unit)? = null
}

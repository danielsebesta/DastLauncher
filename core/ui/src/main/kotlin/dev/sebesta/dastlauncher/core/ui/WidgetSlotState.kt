package dev.sebesta.dastlauncher.core.ui

import androidx.compose.runtime.Stable
import androidx.compose.ui.geometry.Rect

/**
 * The seam between home's touch arbiter and the widget host. Home owns the instance and reads it from touch
 * handlers; the widget slot writes it. Neither side observes it, so the fields are plain.
 */
@Stable
class WidgetSlotState {
    /** Where the widget is, in window pixels, or null while the slot is empty. A touch inside it is the widget's. */
    var bounds: Rect? = null

    /** What home calls when the arbiter decides that a touch on the widget is a long-press. */
    var onLongPress: (() -> Unit)? = null
}

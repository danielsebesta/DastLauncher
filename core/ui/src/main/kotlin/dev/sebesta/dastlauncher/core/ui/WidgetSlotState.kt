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

    /**
     * While the slot edits a widget in place (the resize frame and its grips), where that editor is, in window pixels.
     * Every touch inside it is the editor's own: home neither scrolls, swipes nor long-presses there. Null otherwise.
     */
    var editorBounds: Rect? = null

    /** What home calls when the arbiter decides that a touch on the widget is a long-press. */
    var onLongPress: (() -> Unit)? = null
}

package dev.sebesta.dastlauncher.feature.widgets

import android.content.Intent

/**
 * Things only an activity can do. [uuid] names the placement the screen belongs to, so a launch that
 * throws (configure activity gone, profile locked) can undo exactly that half-added widget instead of
 * crashing home or leaving its pending row behind.
 */
internal sealed interface WidgetsEffect {
    val uuid: String

    data class OpenBindConsent(val intent: Intent, override val uuid: String) : WidgetsEffect

    data class OpenConfigure(
        val appWidgetId: Int,
        override val uuid: String,
        val reconfiguring: Boolean = false,
    ) : WidgetsEffect
}

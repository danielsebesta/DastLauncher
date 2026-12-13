package dev.sebesta.dastlauncher.feature.widgets

import android.content.Intent

/** Things only an activity can do. */
internal sealed interface WidgetsEffect {
    data class OpenBindConsent(val intent: Intent) : WidgetsEffect

    data class OpenConfigure(val appWidgetId: Int) : WidgetsEffect
}

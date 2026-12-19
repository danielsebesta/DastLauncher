package dev.sebesta.dastlauncher.feature.widgets

import android.content.Intent

internal sealed interface WidgetsEffect {
    val uuid: String

    data class OpenBindConsent(val intent: Intent, override val uuid: String) : WidgetsEffect

    data class OpenConfigure(
        val appWidgetId: Int,
        override val uuid: String,
        val reconfiguring: Boolean = false,
    ) : WidgetsEffect
}

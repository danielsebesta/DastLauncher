package dev.sebesta.dastlauncher.data.shortcuts

import dev.sebesta.dastlauncher.data.widgets.WidgetPinDestination

internal sealed interface PinRequestEffect {
    data object SupersededPendingRequest : PinRequestEffect

    data class Accept(
        val request: PinRequest,
        val widgetDestination: WidgetPinDestination?,
    ) : PinRequestEffect
}

package dev.sebesta.dastlauncher.core.pins

sealed interface PinRequestEffect {
    data object SupersededPendingRequest : PinRequestEffect

    data class Accept(
        val request: PinRequest,
        val widgetDestination: WidgetPinDestination?,
    ) : PinRequestEffect
}

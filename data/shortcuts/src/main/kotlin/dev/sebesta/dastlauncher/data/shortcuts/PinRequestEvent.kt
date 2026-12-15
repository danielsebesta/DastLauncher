package dev.sebesta.dastlauncher.data.shortcuts

import dev.sebesta.dastlauncher.data.widgets.WidgetPinDestination

internal sealed interface PinRequestEvent {
    data class HomeRoleChanged(
        val holdsHomeRole: Boolean,
    ) : PinRequestEvent

    data class Received(
        val request: PinRequest,
        val stillValid: Boolean,
        val alreadyPinned: Boolean,
        val defaultWidgetDestination: WidgetPinDestination?,
    ) : PinRequestEvent

    data class WidgetDestinationChanged(
        val destination: WidgetPinDestination,
    ) : PinRequestEvent

    data class ConfirmedAdd(
        val stillValid: Boolean,
    ) : PinRequestEvent

    /** The system refused the request after the user confirmed it, or the host could not place it. */
    data class AcceptRefused(
        val request: PinRequest,
    ) : PinRequestEvent

    data object Cancelled : PinRequestEvent

    data object Closed : PinRequestEvent
}

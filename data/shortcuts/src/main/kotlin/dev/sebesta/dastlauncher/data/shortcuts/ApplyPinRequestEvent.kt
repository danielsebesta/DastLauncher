package dev.sebesta.dastlauncher.data.shortcuts

import dev.sebesta.dastlauncher.data.widgets.WidgetPinDestination

internal fun applyPinRequestEvent(
    state: PinRequestsState,
    event: PinRequestEvent,
): PinRequestTransition = when (event) {
    is PinRequestEvent.HomeRoleChanged -> onHomeRoleChanged(state, event)
    is PinRequestEvent.Received -> onReceived(state, event)
    is PinRequestEvent.WidgetDestinationChanged -> onWidgetDestinationChanged(state, event)
    is PinRequestEvent.ConfirmedAdd -> onConfirmedAdd(state, event)
    is PinRequestEvent.AcceptRefused -> onAcceptRefused(state, event)
    PinRequestEvent.Cancelled -> PinRequestTransition(clearSheet(state))
    PinRequestEvent.Closed -> PinRequestTransition(clearSheet(state))
}

private fun onHomeRoleChanged(
    state: PinRequestsState,
    event: PinRequestEvent.HomeRoleChanged,
): PinRequestTransition {
    val next = state.copy(holdsHomeRole = event.holdsHomeRole)
    return if (event.holdsHomeRole) {
        PinRequestTransition(next)
    } else {
        PinRequestTransition(next.copy(sheet = null))
    }
}

private fun onReceived(
    state: PinRequestsState,
    event: PinRequestEvent.Received,
): PinRequestTransition {
    if (!state.holdsHomeRole) {
        return PinRequestTransition(state)
    }
    val superseded = state.sheet != null
    val sheet = sheetForIncoming(
        request = event.request,
        stillValid = event.stillValid,
        alreadyPinned = event.alreadyPinned,
        defaultWidgetDestination = event.defaultWidgetDestination,
    )
    val effects = if (superseded) {
        listOf(PinRequestEffect.SupersededPendingRequest)
    } else {
        emptyList()
    }
    return PinRequestTransition(state.copy(sheet = sheet), effects)
}

private fun onWidgetDestinationChanged(
    state: PinRequestsState,
    event: PinRequestEvent.WidgetDestinationChanged,
): PinRequestTransition {
    val current = state.sheet as? PinConfirmationSheet.ConfirmAdd
    val updated = if (current != null && current.request.kind == PinRequestKind.AppWidget) {
        current.copy(widgetDestination = event.destination)
    } else {
        null
    }
    val next = if (updated != null) state.copy(sheet = updated) else state
    return PinRequestTransition(next)
}

private fun onConfirmedAdd(
    state: PinRequestsState,
    event: PinRequestEvent.ConfirmedAdd,
): PinRequestTransition = when (val current = state.sheet as? PinConfirmationSheet.ConfirmAdd) {
    null -> PinRequestTransition(state)

    else -> if (!event.stillValid) {
        PinRequestTransition(state.copy(sheet = PinConfirmationSheet.CannotAddAnymore(current.request)))
    } else {
        val destination = if (current.request.kind == PinRequestKind.AppWidget) {
            current.widgetDestination
        } else {
            null
        }
        PinRequestTransition(
            clearSheet(state),
            listOf(PinRequestEffect.Accept(current.request, destination)),
        )
    }
}

private fun onAcceptRefused(
    state: PinRequestsState,
    event: PinRequestEvent.AcceptRefused,
): PinRequestTransition = if (state.holdsHomeRole) {
    PinRequestTransition(state.copy(sheet = PinConfirmationSheet.CannotAddAnymore(event.request)))
} else {
    PinRequestTransition(state)
}

private fun clearSheet(state: PinRequestsState): PinRequestsState = state.copy(sheet = null)

private fun sheetForIncoming(
    request: PinRequest,
    stillValid: Boolean,
    alreadyPinned: Boolean,
    defaultWidgetDestination: WidgetPinDestination?,
): PinConfirmationSheet = when {
    request.profileKind == PinProfileKind.Private -> PinConfirmationSheet.PrivateSpaceRefused(request)

    alreadyPinned -> PinConfirmationSheet.AlreadyInFavourites(request)

    !stillValid -> PinConfirmationSheet.CannotAddAnymore(request)

    else -> {
        val widgetDestination = if (request.kind == PinRequestKind.AppWidget) {
            defaultWidgetDestination
        } else {
            null
        }
        PinConfirmationSheet.ConfirmAdd(request, widgetDestination)
    }
}

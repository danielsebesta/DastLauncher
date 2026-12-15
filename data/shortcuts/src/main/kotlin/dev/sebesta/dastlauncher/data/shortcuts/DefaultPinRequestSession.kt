package dev.sebesta.dastlauncher.data.shortcuts

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

internal class DefaultPinRequestSession @Inject constructor(
    private val reader: PinRequestReader,
    private val favourites: PinFavourites,
) : PinRequestSession {
    private var state = PinRequestsState.initial(holdsHomeRole = reader.holdsHomeRole())
    private var current: IncomingPinRequest? = null
    private val sheetState = MutableStateFlow<PinSheet?>(null)

    override val sheet: StateFlow<PinSheet?> = sheetState.asStateFlow()

    override suspend fun receive(request: IncomingPinRequest): Boolean {
        val facts = request.toFacts()
        apply(PinRequestEvent.HomeRoleChanged(reader.holdsHomeRole()))
        val alreadyPinned = favourites.isPinned(facts)
        apply(
            PinRequestEvent.Received(
                request = facts,
                stillValid = request.isValid(),
                alreadyPinned = alreadyPinned,
                // No widget is placed from here, so there is no destination to offer.
                defaultWidgetDestination = null,
            ),
        )
        current = request.takeIf { state.sheet != null }
        return state.sheet != null
    }

    override suspend fun confirm(): PinOutcome {
        val request = current ?: return PinOutcome.NotAdded
        val accept = apply(PinRequestEvent.ConfirmedAdd(stillValid = request.isValid()))
            .effects
            .filterIsInstance<PinRequestEffect.Accept>()
            .firstOrNull()
            ?: return PinOutcome.NotAdded
        return acceptShortcut(request, accept.request)
    }

    override fun cancel() {
        apply(PinRequestEvent.Cancelled)
        current = null
    }

    override fun close() {
        apply(PinRequestEvent.Closed)
        current = null
    }

    private suspend fun acceptShortcut(request: IncomingPinRequest, facts: PinRequest): PinOutcome {
        if (!request.accept()) {
            apply(PinRequestEvent.AcceptRefused(facts))
            return PinOutcome.NotAdded
        }
        // The system pinned it already. A favourite that is there by now is as good as one added here.
        if (!favourites.add(facts) && !favourites.isPinned(facts)) {
            apply(PinRequestEvent.AcceptRefused(facts))
            return PinOutcome.NotAdded
        }
        current = null
        return PinOutcome.ShortcutAdded
    }

    private fun apply(event: PinRequestEvent): PinRequestTransition {
        val transition = applyPinRequestEvent(state, event)
        state = transition.state
        sheetState.value = state.sheet?.toSheet()
        return transition
    }
}

private fun IncomingPinRequest.toFacts() = PinRequest(
    kind = PinRequestKind.Shortcut,
    packageName = packageName,
    itemId = itemId,
    profileKind = profileKind,
    profileSerial = profileSerial,
    label = label,
    requestingAppLabel = requestingAppLabel,
)

private fun PinConfirmationSheet.toSheet(): PinSheet = PinSheet(
    variant = when (this) {
        is PinConfirmationSheet.ConfirmAdd -> PinSheetVariant.Confirm
        is PinConfirmationSheet.AlreadyInFavourites -> PinSheetVariant.AlreadyInFavourites
        is PinConfirmationSheet.CannotAddAnymore -> PinSheetVariant.CannotAddAnymore
        is PinConfirmationSheet.PrivateSpaceRefused -> PinSheetVariant.PrivateSpaceRefused
    },
    kind = request.kind,
    label = request.label,
    requestingAppLabel = request.requestingAppLabel,
    profileKind = request.profileKind,
)

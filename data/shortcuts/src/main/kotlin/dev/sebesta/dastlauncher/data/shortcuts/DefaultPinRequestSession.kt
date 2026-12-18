package dev.sebesta.dastlauncher.data.shortcuts

import dev.sebesta.dastlauncher.data.widgets.WidgetPinDestination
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
        apply(
            PinRequestEvent.Received(
                request = facts,
                stillValid = request.isValid(),
                alreadyPinned = facts.kind == PinRequestKind.Shortcut && favourites.isPinned(facts),
                defaultWidgetDestination = facts.kind.defaultDestination,
            ),
        )
        current = request.takeIf { state.sheet != null }
        return state.sheet != null
    }

    override suspend fun receiveAndConfirm(request: IncomingPinRequest): PinOutcome? {
        if (!receive(request)) return null
        val sheet = sheetState.value ?: return null
        // Only a plain shortcut confirmation is answered silently: the browser already asked. Widgets keep
        // their sheet, and so do duplicates, lapsed requests and Private Space refusals.
        if (sheet.kind != PinRequestKind.Shortcut || sheet.variant != PinSheetVariant.Confirm) return null
        return confirm()
    }

    override suspend fun confirm(): PinOutcome {
        val request = current ?: return PinOutcome.NotAdded
        val accept = apply(PinRequestEvent.ConfirmedAdd(stillValid = request.isValid()))
            .effects
            .filterIsInstance<PinRequestEffect.Accept>()
            .firstOrNull()
            ?: return PinOutcome.NotAdded
        return when (accept.request.kind) {
            PinRequestKind.Shortcut -> acceptShortcut(request, accept.request)
            PinRequestKind.AppWidget -> acceptWidget(request, accept.request, accept.widgetDestination)
        }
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
        if (request.accept(destination = null) != PinAccept.Accepted) {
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

    /** The request saves and places the widget itself; this only reports what the system answered. */
    private suspend fun acceptWidget(
        request: IncomingPinRequest,
        facts: PinRequest,
        destination: WidgetPinDestination?,
    ): PinOutcome = when (val accept = request.accept(destination)) {
        PinAccept.Accepted -> {
            current = null
            PinOutcome.WidgetAdded
        }

        is PinAccept.Configure -> {
            current = null
            PinOutcome.WidgetNeedsConfiguration(accept.appWidgetId)
        }

        PinAccept.Refused -> {
            apply(PinRequestEvent.AcceptRefused(facts))
            PinOutcome.NotAdded
        }
    }

    private fun apply(event: PinRequestEvent): PinRequestTransition {
        val transition = applyPinRequestEvent(state, event)
        state = transition.state
        sheetState.value = state.sheet?.toSheet()
        return transition
    }
}

/**
 * Where a widget the user accepts is placed. The widget page is refused on purpose (parity conflict 12), so home is
 * the only destination and the sheet offers no choice.
 */
private val PinRequestKind.defaultDestination: WidgetPinDestination?
    get() = when (this) {
        PinRequestKind.Shortcut -> null
        PinRequestKind.AppWidget -> WidgetPinDestination.HomeInline
    }

private fun IncomingPinRequest.toFacts() = PinRequest(
    kind = kind,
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

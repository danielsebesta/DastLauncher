package dev.sebesta.dastlauncher.data.shortcuts

import dev.sebesta.dastlauncher.data.shortcuts.PinRequestFixture.privateShortcut
import dev.sebesta.dastlauncher.data.shortcuts.PinRequestFixture.receive
import dev.sebesta.dastlauncher.data.shortcuts.PinRequestFixture.shortcut
import dev.sebesta.dastlauncher.data.shortcuts.PinRequestFixture.widget
import dev.sebesta.dastlauncher.data.shortcuts.PinRequestFixture.workShortcut
import dev.sebesta.dastlauncher.data.widgets.WidgetPinDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ApplyPinRequestEventTest {
    @Test
    fun ignoresRequestsWithoutTheHomeRole() {
        val start = PinRequestsState.initial(holdsHomeRole = false)
        val result = applyPinRequestEvent(start, receive())
        assertEquals(start, result.state)
        assertTrue(result.effects.isEmpty())
    }

    @Test
    fun clearsPendingSheetWhenHomeRoleIsLost() {
        var state = PinRequestsState.initial(holdsHomeRole = true)
        state = applyPinRequestEvent(state, receive()).state
        state = applyPinRequestEvent(state, PinRequestEvent.HomeRoleChanged(false)).state
        assertNull(state.sheet)
    }

    @Test
    fun confirmsAValidShortcut() {
        var state = PinRequestsState.initial(holdsHomeRole = true)
        state = applyPinRequestEvent(state, receive(shortcut)).state
        val confirm = state.sheet as PinConfirmationSheet.ConfirmAdd
        assertNull(confirm.widgetDestination)
        val result = applyPinRequestEvent(state, PinRequestEvent.ConfirmedAdd(stillValid = true))
        assertNull(result.state.sheet)
        assertEquals(
            listOf(PinRequestEffect.Accept(shortcut, widgetDestination = null)),
            result.effects,
        )
    }

    @Test
    fun confirmsAValidWidgetWithSelectedDestination() {
        var state = PinRequestsState.initial(holdsHomeRole = true)
        state = applyPinRequestEvent(state, receive(widget)).state
        state = applyPinRequestEvent(
            state,
            PinRequestEvent.WidgetDestinationChanged(WidgetPinDestination.HomeInline),
        ).state
        val result = applyPinRequestEvent(state, PinRequestEvent.ConfirmedAdd(stillValid = true))
        assertEquals(
            listOf(PinRequestEffect.Accept(widget, WidgetPinDestination.HomeInline)),
            result.effects,
        )
    }

    @Test
    fun cancelAndCloseStoreNothing() {
        var state = PinRequestsState.initial(holdsHomeRole = true)
        state = applyPinRequestEvent(state, receive()).state
        assertTrue(applyPinRequestEvent(state, PinRequestEvent.Cancelled).effects.isEmpty())
        state = applyPinRequestEvent(state, receive()).state
        assertTrue(applyPinRequestEvent(state, PinRequestEvent.Closed).effects.isEmpty())
    }

    @Test
    fun showsTerminalSheetsFromTheSpec() {
        val start = PinRequestsState.initial(holdsHomeRole = true)
        assertEquals(
            PinConfirmationSheet.AlreadyInFavourites(shortcut),
            applyPinRequestEvent(start, receive(alreadyPinned = true)).state.sheet,
        )
        assertEquals(
            PinConfirmationSheet.CannotAddAnymore(shortcut),
            applyPinRequestEvent(start, receive(stillValid = false)).state.sheet,
        )
        assertEquals(
            PinConfirmationSheet.PrivateSpaceRefused(privateShortcut),
            applyPinRequestEvent(start, receive(privateShortcut)).state.sheet,
        )
    }

    @Test
    fun rejectsAddWhenValidityExpires() {
        var state = PinRequestsState.initial(holdsHomeRole = true)
        state = applyPinRequestEvent(state, receive()).state
        val result = applyPinRequestEvent(state, PinRequestEvent.ConfirmedAdd(stillValid = false))
        assertEquals(PinConfirmationSheet.CannotAddAnymore(shortcut), result.state.sheet)
        assertTrue(result.effects.isEmpty())
    }

    @Test
    fun replacesAnOpenConfirmationWithTheNewerRequest() {
        var state = PinRequestsState.initial(holdsHomeRole = true)
        state = applyPinRequestEvent(state, receive(shortcut)).state
        val replaced = applyPinRequestEvent(state, receive(workShortcut))
        assertEquals(PinConfirmationSheet.ConfirmAdd(workShortcut, null), replaced.state.sheet)
        assertEquals(listOf(PinRequestEffect.SupersededPendingRequest), replaced.effects)
    }

    @Test
    fun aRefusedAcceptTurnsIntoTheCannotAddSheet() {
        var state = PinRequestsState.initial(holdsHomeRole = true)
        state = applyPinRequestEvent(state, receive()).state

        val result = applyPinRequestEvent(state, PinRequestEvent.AcceptRefused(shortcut))

        assertEquals(PinConfirmationSheet.CannotAddAnymore(shortcut), result.state.sheet)
        assertTrue(result.effects.isEmpty())
    }

    @Test
    fun aRefusedAcceptWithoutTheHomeRoleChangesNothing() {
        val start = PinRequestsState.initial(holdsHomeRole = false)

        val result = applyPinRequestEvent(start, PinRequestEvent.AcceptRefused(shortcut))

        assertEquals(start, result.state)
    }
}

package dev.sebesta.dastlauncher.data.shortcuts

import android.content.Intent
import android.graphics.Bitmap
import dev.sebesta.dastlauncher.data.widgets.WidgetPinDestination
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DefaultPinRequestSessionTest {
    private val request = FakeIncomingPinRequest()
    private val favourites = FakePinFavourites()
    private val reader = FakePinRequestReader()
    private val session = DefaultPinRequestSession(reader, favourites)

    @Test
    fun asksToConfirmAValidShortcut() = runTest {
        assertTrue(session.receive(request))

        assertEquals(PinSheetVariant.Confirm, session.sheet.value?.variant)
        assertEquals("Example site", session.sheet.value?.label)
        assertEquals("Browser", session.sheet.value?.requestingAppLabel)
    }

    @Test
    fun aShortcutConfirmedInTheBrowserIsAddedWithoutAskingAgain() = runTest {
        assertEquals(PinOutcome.ShortcutAdded, session.receiveAndConfirm(request))

        assertTrue(request.accepted)
        assertEquals(listOf(favourites.key), favourites.added)
        assertNull(session.sheet.value)
    }

    @Test
    fun anAlreadyPinnedShortcutStillShowsItsSheet() = runTest {
        favourites.pinned = true

        assertNull(session.receiveAndConfirm(request))
        assertEquals(PinSheetVariant.AlreadyInFavourites, session.sheet.value?.variant)
        assertFalse(request.accepted)
    }

    @Test
    fun aPrivateSpaceShortcutIsNeverAutoAccepted() = runTest {
        request.profileKind = PinProfileKind.Private

        assertNull(session.receiveAndConfirm(request))
        assertEquals(PinSheetVariant.PrivateSpaceRefused, session.sheet.value?.variant)
        assertFalse(request.accepted)
        assertTrue(favourites.added.isEmpty())
    }

    @Test
    fun aWidgetStillAsksBeforeItIsPlaced() = runTest {
        request.kind = PinRequestKind.AppWidget

        assertNull(session.receiveAndConfirm(request))
        assertEquals(PinRequestKind.AppWidget, session.sheet.value?.kind)
        assertFalse(request.accepted)
    }

    @Test
    fun showsNoSheetWithoutTheHomeRole() = runTest {
        reader.holdsHomeRole = false

        assertFalse(session.receive(request))
        assertNull(session.sheet.value)
    }

    @Test
    fun addingAcceptsTheRequestAndAppendsTheFavourite() = runTest {
        session.receive(request)

        assertEquals(PinOutcome.ShortcutAdded, session.confirm())
        assertTrue(request.accepted)
        assertEquals(listOf(favourites.key), favourites.added)
        assertNull(session.sheet.value)
    }

    @Test
    fun aRefusedAcceptStoresNothing() = runTest {
        request.acceptResult = PinAccept.Refused
        session.receive(request)

        assertEquals(PinOutcome.NotAdded, session.confirm())
        assertTrue(favourites.added.isEmpty())
        assertEquals(PinSheetVariant.CannotAddAnymore, session.sheet.value?.variant)
    }

    @Test
    fun aShortcutThatIsAlreadyThereIsNotAddedTwice() = runTest {
        favourites.pinned = true
        session.receive(request)

        assertEquals(PinSheetVariant.AlreadyInFavourites, session.sheet.value?.variant)
        assertEquals(PinOutcome.NotAdded, session.confirm())
        assertFalse(request.accepted)
        assertTrue(favourites.added.isEmpty())
    }

    @Test
    fun aRequestThatLapsedCannotBeAdded() = runTest {
        request.valid = false
        session.receive(request)

        assertEquals(PinSheetVariant.CannotAddAnymore, session.sheet.value?.variant)
        assertEquals(PinOutcome.NotAdded, session.confirm())
        assertFalse(request.accepted)
    }

    @Test
    fun aPrivateSpaceRequestIsRefusedAndNeverStored() = runTest {
        request.profileKind = PinProfileKind.Private
        session.receive(request)

        assertEquals(PinSheetVariant.PrivateSpaceRefused, session.sheet.value?.variant)
        assertEquals(PinOutcome.NotAdded, session.confirm())
        assertFalse(request.accepted)
        assertTrue(favourites.added.isEmpty())
    }

    @Test
    fun cancellingStoresNothing() = runTest {
        session.receive(request)

        session.cancel()

        assertNull(session.sheet.value)
        assertFalse(request.accepted)
        assertTrue(favourites.added.isEmpty())
    }

    @Test
    fun aWidgetIsAcceptedOnHome() = runTest {
        request.kind = PinRequestKind.AppWidget
        session.receive(request)

        assertEquals(PinRequestKind.AppWidget, session.sheet.value?.kind)
        assertEquals(PinOutcome.WidgetAdded, session.confirm())
        assertTrue(request.accepted)
        assertEquals(WidgetPinDestination.HomeInline, request.destination)
        assertTrue(favourites.added.isEmpty())
        assertNull(session.sheet.value)
    }

    @Test
    fun aWidgetThatAsksForItsConfigureScreenIsPlacedLater() = runTest {
        request.kind = PinRequestKind.AppWidget
        request.acceptResult = PinAccept.Configure(appWidgetId = 42)
        session.receive(request)

        assertEquals(PinOutcome.WidgetNeedsConfiguration(42), session.confirm())
        assertTrue(favourites.added.isEmpty())
    }

    @Test
    fun aRefusedWidgetPlacesNothing() = runTest {
        request.kind = PinRequestKind.AppWidget
        request.acceptResult = PinAccept.Refused
        session.receive(request)

        assertEquals(PinOutcome.NotAdded, session.confirm())
        assertEquals(PinSheetVariant.CannotAddAnymore, session.sheet.value?.variant)
        assertTrue(favourites.added.isEmpty())
    }

    @Test
    fun aWidgetThatLapsedCannotBeAdded() = runTest {
        request.kind = PinRequestKind.AppWidget
        request.valid = false
        session.receive(request)

        assertEquals(PinSheetVariant.CannotAddAnymore, session.sheet.value?.variant)
        assertFalse(request.accepted)
    }

    @Test
    fun aPrivateSpaceWidgetIsRefusedAndNeverStored() = runTest {
        request.kind = PinRequestKind.AppWidget
        request.profileKind = PinProfileKind.Private
        session.receive(request)

        assertEquals(PinSheetVariant.PrivateSpaceRefused, session.sheet.value?.variant)
        assertEquals(PinOutcome.NotAdded, session.confirm())
        assertFalse(request.accepted)
    }

    @Test
    fun aWorkRequestCarriesItsProfileToTheSheet() = runTest {
        request.profileKind = PinProfileKind.Work
        request.profileSerial = 10L

        session.receive(request)

        assertEquals(PinProfileKind.Work, session.sheet.value?.profileKind)
    }
}

internal class FakeIncomingPinRequest : IncomingPinRequest {
    override var kind = PinRequestKind.Shortcut
    override val packageName = "com.example.browser"
    override val itemId = "pin-home"
    override val label = "Example site"
    override val requestingAppLabel = "Browser"
    override var profileKind = PinProfileKind.Personal
    override var profileSerial = 0L

    var valid = true
    var acceptResult: PinAccept = PinAccept.Accepted
    var accepted = false
    var destination: WidgetPinDestination? = null

    override fun isValid(): Boolean = valid

    override fun icon(sizePx: Int): Bitmap? = null

    override suspend fun accept(destination: WidgetPinDestination?): PinAccept {
        accepted = true
        this.destination = destination
        return acceptResult
    }

    override fun toString(): String = "FakeIncomingPinRequest()"
}

internal class FakePinRequestReader(var holdsHomeRole: Boolean = true) : PinRequestReader {
    override fun holdsHomeRole(): Boolean = holdsHomeRole

    override fun read(intent: Intent): IncomingPinRequest? = null
}

internal class FakePinFavourites : PinFavourites {
    val key = "com.example.browser/pin-home"
    var pinned = false
    val added = mutableListOf<String>()

    override suspend fun isPinned(request: PinRequest): Boolean = pinned

    override suspend fun add(request: PinRequest): Boolean {
        if (pinned) return false
        added += "${request.packageName}/${request.itemId}"
        return true
    }
}

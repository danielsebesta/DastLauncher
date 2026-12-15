package dev.sebesta.dastlauncher.pin

import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.shortcuts.IncomingPinRequest
import dev.sebesta.dastlauncher.data.shortcuts.PinOutcome
import dev.sebesta.dastlauncher.data.shortcuts.PinProfileKind
import dev.sebesta.dastlauncher.data.shortcuts.PinRequestKind
import dev.sebesta.dastlauncher.data.shortcuts.PinRequestReader
import dev.sebesta.dastlauncher.data.shortcuts.PinRequestSession
import dev.sebesta.dastlauncher.data.shortcuts.PinSheet
import dev.sebesta.dastlauncher.data.shortcuts.PinSheetVariant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class PinRequestViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val context = ApplicationProvider.getApplicationContext<Application>()
    private val reader = FakePinRequestReader()
    private val session = FakePinRequestSession()

    // Built inside each test: the scope captures Dispatchers.Main when the ViewModel is created, and the rule
    // replaces Main only once the test starts.
    private fun viewModel() = PinRequestViewModel(reader, session, context)

    @Test
    fun anIntentWithoutARequestClosesTheScreen() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = viewModel()
        viewModel.open(Intent())

        val state = viewModel.uiState.first { it.isDone }
        assertNull(state.sheet)
    }

    @Test
    fun aUsableRequestShowsItsSheet() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = viewModel()
        ask(viewModel)

        assertEquals(PinSheetVariant.Confirm, viewModel.uiState.first { it.sheet != null }.sheet?.variant)
        assertFalse(viewModel.uiState.value.isDone)
    }

    @Test
    fun aRequestTheSessionWillNotAskAboutClosesTheScreen() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = viewModel()
        reader.request = FakeIncomingPinRequest()
        session.answer = false

        viewModel.open(Intent())

        assertTrue(viewModel.uiState.first { it.isDone }.isDone)
    }

    @Test
    fun anAddedShortcutClosesTheScreen() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = viewModel()
        ask(viewModel)

        viewModel.onEvent(PinRequestUiEvent.Add)

        assertTrue(session.confirmed)
        assertTrue(viewModel.uiState.first { it.isDone }.isDone)
    }

    @Test
    fun aRefusedAddKeepsTheSheetOnScreen() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = viewModel()
        ask(viewModel)
        session.outcome = PinOutcome.NotAdded

        viewModel.onEvent(PinRequestUiEvent.Add)

        assertFalse(viewModel.uiState.value.isDone)
        session.show(PinSheetVariant.CannotAddAnymore)
        assertEquals(
            PinSheetVariant.CannotAddAnymore,
            viewModel.uiState.first { it.sheet?.variant == PinSheetVariant.CannotAddAnymore }.sheet?.variant,
        )
    }

    @Test
    fun cancellingStoresNothingAndClosesTheScreen() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = viewModel()
        ask(viewModel)

        viewModel.onEvent(PinRequestUiEvent.Cancel)

        assertTrue(session.cancelled)
        assertTrue(viewModel.uiState.first { it.isDone }.isDone)
    }

    @Test
    fun closingTheTerminalSheetClosesTheScreen() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = viewModel()
        reader.request = FakeIncomingPinRequest()
        session.show(PinSheetVariant.PrivateSpaceRefused)
        viewModel.open(Intent())
        viewModel.uiState.first { it.sheet != null }

        viewModel.onEvent(PinRequestUiEvent.Close)

        assertTrue(session.closed)
        assertTrue(viewModel.uiState.first { it.isDone }.isDone)
    }

    /** Opens a usable request and waits until its sheet is on screen. */
    private suspend fun ask(viewModel: PinRequestViewModel) {
        reader.request = FakeIncomingPinRequest()
        session.outcome = PinOutcome.ShortcutAdded
        session.show(PinSheetVariant.Confirm)
        viewModel.open(Intent())
        viewModel.uiState.first { it.sheet != null }
    }
}

private class FakePinRequestReader : PinRequestReader {
    var request: IncomingPinRequest? = null

    override fun holdsHomeRole(): Boolean = true

    override fun read(intent: Intent): IncomingPinRequest? = request
}

private class FakeIncomingPinRequest : IncomingPinRequest {
    override val packageName = "com.example.browser"
    override val itemId = "pin-home"
    override val profileKind = PinProfileKind.Personal
    override val profileSerial = 0L
    override val label = "Example site"
    override val requestingAppLabel = "Browser"

    override fun isValid(): Boolean = true

    override fun icon(sizePx: Int): Bitmap? = null

    override fun accept(): Boolean = true

    override fun toString(): String = "FakeIncomingPinRequest()"
}

private class FakePinRequestSession : PinRequestSession {
    private val sheetState = MutableStateFlow<PinSheet?>(null)

    override val sheet: StateFlow<PinSheet?> = sheetState

    var answer = true
    var outcome: PinOutcome = PinOutcome.NotAdded
    var confirmed = false
    var cancelled = false
    var closed = false

    fun show(variant: PinSheetVariant) {
        sheetState.value = PinSheet(
            variant = variant,
            kind = PinRequestKind.Shortcut,
            label = "Example site",
            requestingAppLabel = "Browser",
            profileKind = PinProfileKind.Personal,
        )
    }

    override suspend fun receive(request: IncomingPinRequest): Boolean = answer

    override suspend fun confirm(): PinOutcome {
        confirmed = true
        if (outcome == PinOutcome.ShortcutAdded) sheetState.value = null
        return outcome
    }

    override fun cancel() {
        cancelled = true
        sheetState.value = null
    }

    override fun close() {
        closed = true
        sheetState.value = null
    }
}

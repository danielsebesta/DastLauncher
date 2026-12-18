package dev.sebesta.dastlauncher.pin

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import androidx.test.core.app.ApplicationProvider
import dev.sebesta.dastlauncher.core.testing.MainDispatcherRule
import dev.sebesta.dastlauncher.data.shortcuts.IncomingPinRequest
import dev.sebesta.dastlauncher.data.shortcuts.PinAccept
import dev.sebesta.dastlauncher.data.shortcuts.PinOutcome
import dev.sebesta.dastlauncher.data.shortcuts.PinProfileKind
import dev.sebesta.dastlauncher.data.shortcuts.PinRequestKind
import dev.sebesta.dastlauncher.data.shortcuts.PinRequestReader
import dev.sebesta.dastlauncher.data.shortcuts.PinRequestSession
import dev.sebesta.dastlauncher.data.shortcuts.PinSheet
import dev.sebesta.dastlauncher.data.shortcuts.PinSheetVariant
import dev.sebesta.dastlauncher.data.widgets.WidgetPinDestination
import dev.sebesta.dastlauncher.feature.widgets.pin.PinnedWidgetRequest
import dev.sebesta.dastlauncher.feature.widgets.pin.WidgetPinRequests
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
    private val widgetRequests = FakeWidgetPinRequests()
    private val session = FakePinRequestSession()

    // Built inside each test: the scope captures Dispatchers.Main when the ViewModel is created, and the rule
    // replaces Main only once the test starts.
    private fun viewModel() = PinRequestViewModel(reader, widgetRequests, session, context)

    @Test
    fun anIntentWithoutARequestClosesTheScreen() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = viewModel()
        viewModel.open(Intent())

        val state = viewModel.uiState.first { it.isDone }
        assertNull(state.sheet)
    }

    @Test
    fun aShortcutIsAddedWithoutASheet() = runTest(mainDispatcherRule.testDispatcher) {
        // The browser already asked; the launcher must not ask a second time over it.
        val viewModel = viewModel()
        reader.request = FakeIncomingPinRequest()
        session.show(PinSheetVariant.Confirm)

        viewModel.open(Intent())

        val state = viewModel.uiState.first { it.isDone }
        assertNull(state.sheet)
        assertTrue(session.confirmed)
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
    fun anAddedWidgetClosesTheScreen() = runTest(mainDispatcherRule.testDispatcher) {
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

    @Test
    fun aWidgetRequestIsAnsweredWhenTheShortcutReaderHasNothing() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = viewModel()
        val widget = FakePinnedWidgetRequest()
        widgetRequests.request = widget
        session.show(PinSheetVariant.Confirm, PinRequestKind.AppWidget)

        viewModel.open(Intent())

        assertEquals(widget, widgetRequests.asked)
        assertEquals(PinRequestKind.AppWidget, viewModel.uiState.first { it.sheet != null }.sheet?.kind)
    }

    @Test
    fun aWidgetThatNeedsItsConfigureScreenKeepsTheScreenOpen() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = viewModel()
        val widget = FakePinnedWidgetRequest()
        widgetRequests.request = widget
        session.outcome = PinOutcome.WidgetNeedsConfiguration(appWidgetId = 42)
        session.show(PinSheetVariant.Confirm, PinRequestKind.AppWidget)
        viewModel.open(Intent())
        viewModel.uiState.first { it.sheet != null }

        viewModel.onEvent(PinRequestUiEvent.Add)

        val state = viewModel.uiState.first { it.configureAppWidgetId != null }
        assertEquals(42, state.configureAppWidgetId)
        assertFalse(state.isDone)
    }

    @Test
    fun theConfigureAnswerPlacesTheWidgetAndClosesTheScreen() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = viewModel()
        val widget = FakePinnedWidgetRequest()
        widgetRequests.request = widget
        session.outcome = PinOutcome.WidgetNeedsConfiguration(appWidgetId = 42)
        session.show(PinSheetVariant.Confirm, PinRequestKind.AppWidget)
        viewModel.open(Intent())
        viewModel.uiState.first { it.sheet != null }
        viewModel.onEvent(PinRequestUiEvent.Add)
        viewModel.uiState.first { it.configureAppWidgetId != null }

        viewModel.onConfigureResult(configured = true)

        assertEquals(true, widget.configured)
        assertTrue(viewModel.uiState.first { it.isDone }.isDone)
    }

    @Test
    fun aWidgetTheUserDoesNotAcceptPlacesNothing() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = viewModel()
        val widget = FakePinnedWidgetRequest()
        widgetRequests.request = widget
        session.show(PinSheetVariant.Confirm, PinRequestKind.AppWidget)
        viewModel.open(Intent())
        viewModel.uiState.first { it.sheet != null }

        viewModel.onEvent(PinRequestUiEvent.Cancel)

        assertTrue(session.cancelled)
        assertTrue(viewModel.uiState.first { it.isDone }.isDone)
        assertNull(widget.configured)
    }

    /** Opens a widget request, which still asks, and waits until its sheet is on screen. */
    private suspend fun ask(viewModel: PinRequestViewModel) {
        widgetRequests.request = FakePinnedWidgetRequest()
        session.outcome = PinOutcome.WidgetAdded
        session.show(PinSheetVariant.Confirm, PinRequestKind.AppWidget)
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
    override val kind = PinRequestKind.Shortcut
    override val packageName = "com.example.browser"
    override val itemId = "pin-home"
    override val profileKind = PinProfileKind.Personal
    override val profileSerial = 0L
    override val label = "Example site"
    override val requestingAppLabel = "Browser"

    override fun isValid(): Boolean = true

    override fun icon(sizePx: Int): Bitmap? = null

    override suspend fun accept(destination: WidgetPinDestination?): PinAccept = PinAccept.Accepted

    override fun toString(): String = "FakeIncomingPinRequest()"
}

private class FakeWidgetPinRequests : WidgetPinRequests {
    var request: PinnedWidgetRequest? = null

    /** The request the screen asked about, so a test can tell the widget path was taken. */
    var asked: PinnedWidgetRequest? = null
        private set

    override fun read(intent: Intent): PinnedWidgetRequest? = request?.also { asked = it }
}

private class FakePinnedWidgetRequest : PinnedWidgetRequest {
    override val kind = PinRequestKind.AppWidget
    override val packageName = "com.example.weather"
    override val itemId = "com.example.weather.WeatherProvider"
    override val profileKind = PinProfileKind.Personal
    override val profileSerial = 0L
    override val label = "Weather"
    override val requestingAppLabel = "Weather"

    var configured: Boolean? = null

    override fun isValid(): Boolean = true

    override fun icon(sizePx: Int): Bitmap? = null

    override suspend fun accept(destination: WidgetPinDestination?): PinAccept = PinAccept.Configure(appWidgetId = 42)

    override fun startConfigure(activity: Activity): Boolean = true

    override suspend fun finishConfigure(configured: Boolean): Boolean {
        this.configured = configured
        return configured
    }

    override fun toString(): String = "FakePinnedWidgetRequest()"
}

private class FakePinRequestSession : PinRequestSession {
    private val sheetState = MutableStateFlow<PinSheet?>(null)

    override val sheet: StateFlow<PinSheet?> = sheetState

    var answer = true
    var outcome: PinOutcome = PinOutcome.NotAdded
    var confirmed = false
    var cancelled = false
    var closed = false

    fun show(variant: PinSheetVariant, kind: PinRequestKind = PinRequestKind.Shortcut) {
        sheetState.value = PinSheet(
            variant = variant,
            kind = kind,
            label = "Example site",
            requestingAppLabel = "Browser",
            profileKind = PinProfileKind.Personal,
        )
    }

    override suspend fun receive(request: IncomingPinRequest): Boolean = answer

    override suspend fun receiveAndConfirm(request: IncomingPinRequest): PinOutcome? {
        if (!answer) {
            sheetState.value = null
            return null
        }
        val sheet = sheetState.value ?: return null
        if (sheet.kind != PinRequestKind.Shortcut || sheet.variant != PinSheetVariant.Confirm) return null
        confirmed = true
        sheetState.value = null
        return PinOutcome.ShortcutAdded
    }

    override suspend fun confirm(): PinOutcome {
        confirmed = true
        if (outcome == PinOutcome.ShortcutAdded || outcome == PinOutcome.WidgetAdded) sheetState.value = null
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

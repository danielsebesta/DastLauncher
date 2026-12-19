package dev.sebesta.dastlauncher.pin

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.data.shortcuts.IncomingPinRequest
import dev.sebesta.dastlauncher.data.shortcuts.PinOutcome
import dev.sebesta.dastlauncher.data.shortcuts.PinRequestReader
import dev.sebesta.dastlauncher.data.shortcuts.PinRequestSession
import dev.sebesta.dastlauncher.feature.widgets.pin.PinnedWidgetRequest
import dev.sebesta.dastlauncher.feature.widgets.pin.WidgetPinRequests
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.math.roundToInt

@HiltViewModel
class PinRequestViewModel @Inject constructor(
    private val reader: PinRequestReader,
    private val widgets: WidgetPinRequests,
    private val session: PinRequestSession,
    @ApplicationContext context: Context,
) : ViewModel() {
    private val iconSizePx = (Sizes.AppIconLarge.value * context.resources.displayMetrics.density).roundToInt()
    private val state = MutableStateFlow(PinRequestUiState())

    private var widget: PinnedWidgetRequest? = null

    private var asking = false

    val uiState: StateFlow<PinRequestUiState> = state.asStateFlow()

    init {
        viewModelScope.launch {
            session.sheet.collect { sheet ->
                if (asking) state.update { it.copy(sheet = sheet) }
            }
        }
    }

    fun open(intent: Intent) {
        viewModelScope.launch {
            widget = null
            asking = false
            val request = reader.read(intent) ?: readWidget(intent) ?: return@launch finish()
            state.update { it.copy(isDone = false, sheet = null) }
            when (session.receiveAndConfirm(request)) {
                PinOutcome.ShortcutAdded -> finish()

                null -> {
                    if (session.sheet.value == null) {
                        finish()
                    } else {
                        asking = true
                        state.update { it.copy(sheet = session.sheet.value) }
                        loadIcon(request)
                    }
                }

                else -> finish()
            }
        }
    }

    private fun readWidget(intent: Intent): IncomingPinRequest? = widgets.read(intent)?.also { widget = it }

    fun onEvent(event: PinRequestUiEvent) {
        when (event) {
            PinRequestUiEvent.Add -> viewModelScope.launch {
                when (val outcome = session.confirm()) {
                    PinOutcome.ShortcutAdded, PinOutcome.WidgetAdded -> finish()

                    is PinOutcome.WidgetNeedsConfiguration ->
                        state.update { it.copy(configureAppWidgetId = outcome.appWidgetId) }

                    PinOutcome.NotAdded -> Unit
                }
            }

            PinRequestUiEvent.Cancel -> {
                session.cancel()
                finish()
            }

            PinRequestUiEvent.Close -> {
                session.close()
                finish()
            }
        }
    }

    fun startConfigure(activity: Activity) {
        val request = widget
        if (request == null || !request.startConfigure(activity)) finish()
    }

    fun onConfigureResult(configured: Boolean) {
        viewModelScope.launch {
            widget?.finishConfigure(configured)
            finish()
        }
    }

    private suspend fun loadIcon(request: IncomingPinRequest) {
        val icon = withContext(Dispatchers.IO) { request.icon(iconSizePx)?.asImageBitmap() }
        state.update { it.copy(icon = icon) }
    }

    private fun finish() = state.update {
        it.copy(sheet = null, icon = null, configureAppWidgetId = null, isDone = true)
    }
}

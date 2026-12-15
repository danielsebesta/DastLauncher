package dev.sebesta.dastlauncher.pin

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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.math.roundToInt

/**
 * One incoming pin request from the system's confirm intent to its answer (app-popup rules 41 to 48). The session
 * decides what the sheet says and keeps everything in memory; this holds the screen's copy of it.
 */
@HiltViewModel
class PinRequestViewModel @Inject constructor(
    private val reader: PinRequestReader,
    private val session: PinRequestSession,
    @ApplicationContext context: Context,
) : ViewModel() {
    private val iconSizePx = (Sizes.AppIconLarge.value * context.resources.displayMetrics.density).roundToInt()
    private val state = MutableStateFlow(PinRequestUiState())

    val uiState: StateFlow<PinRequestUiState> = state.asStateFlow()

    init {
        viewModelScope.launch {
            session.sheet.collect { sheet -> state.update { it.copy(sheet = sheet) } }
        }
    }

    /**
     * Reads [intent] and asks about it. A request arriving while a confirmation is open replaces it, which the
     * session treats as cancelled (rule 46); anything the reader cannot use closes the screen without a word
     * (rules 41 and 50).
     */
    fun open(intent: Intent) {
        viewModelScope.launch {
            val request = reader.read(intent) ?: return@launch finish()
            state.update { it.copy(isDone = false) }
            loadIcon(request)
            if (!session.receive(request)) finish()
        }
    }

    fun onEvent(event: PinRequestUiEvent) {
        when (event) {
            PinRequestUiEvent.Add -> viewModelScope.launch {
                if (session.confirm() == PinOutcome.ShortcutAdded) finish()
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

    private suspend fun loadIcon(request: IncomingPinRequest) {
        val icon = withContext(Dispatchers.IO) { request.icon(iconSizePx)?.asImageBitmap() }
        state.update { it.copy(icon = icon) }
    }

    private fun finish() = state.update { it.copy(sheet = null, icon = null, isDone = true) }
}

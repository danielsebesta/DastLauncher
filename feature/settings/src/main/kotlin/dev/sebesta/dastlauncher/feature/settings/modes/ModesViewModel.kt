package dev.sebesta.dastlauncher.feature.settings.modes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.model.ActiveMode
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.LauncherModes
import dev.sebesta.dastlauncher.core.model.ModeEditorRules
import dev.sebesta.dastlauncher.data.library.ModesStore
import dev.sebesta.dastlauncher.data.library.withManualOverride
import dev.sebesta.dastlauncher.data.settings.ModesOverrideStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.UUID
import javax.inject.Inject

data class ModesUiState(
    val modes: List<LauncherMode> = emptyList(),
    val manualModeId: String? = null,
    val active: ActiveMode = ActiveMode(null, dev.sebesta.dastlauncher.core.model.ModeActivation.None),
    val nfcAvailable: Boolean = false,
) {
    val canAddMode: Boolean get() = ModeEditorRules.canAddMode(modes.size)
}

@HiltViewModel
class ModesViewModel @Inject constructor(
    private val modesStore: ModesStore,
    private val overrideStore: ModesOverrideStore,
) : ViewModel() {
    private val nfcAvailable = MutableStateFlow(false)

    val state: StateFlow<ModesUiState> =
        combine(
            modesStore.modes.withManualOverride(overrideStore.manualModeId),
            nfcAvailable,
            minutes(),
        ) { restored, nfc, _ ->
            val now = LocalDateTime.now()
            ModesUiState(
                modes = restored.modes,
                manualModeId = restored.manualModeId,
                active = LauncherModes.active(
                    modes = restored.modes,
                    manualModeId = restored.manualModeId,
                    tappedNfcTagId = null,
                    day = now.dayOfWeek.value,
                    minute = now.hour * MINUTES_PER_HOUR + now.minute,
                ),
                nfcAvailable = nfc,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), ModesUiState())

    fun setNfcAvailable(available: Boolean) {
        nfcAvailable.value = available
    }

    fun addMode(onCreated: (String) -> Unit) {
        val current = state.value
        if (!current.canAddMode) return
        val mode = LauncherMode(id = UUID.randomUUID().toString(), name = "")
        viewModelScope.launch {
            onCreated(mode.id)
        }
    }

    fun saveMode(mode: LauncherMode) {
        if (!ModeEditorRules.isSaveableName(mode.name)) return
        val current = state.value.modes
        val next = if (current.any { it.id == mode.id }) {
            current.map { if (it.id == mode.id) mode else it }
        } else {
            current + mode
        }
        viewModelScope.launch { modesStore.replaceAll(next) }
    }

    fun deleteMode(modeId: String) {
        val current = state.value
        viewModelScope.launch {
            modesStore.replaceAll(current.modes.filterNot { it.id == modeId })
            val override = ModeEditorRules.overrideAfterDelete(current.manualModeId, modeId)
            if (override != current.manualModeId) overrideStore.setManualModeId(override)
        }
    }

    fun setManualMode(modeId: String?) {
        viewModelScope.launch { overrideStore.setManualModeId(modeId) }
    }

    fun bindTag(modeId: String, tagId: String) {
        val next = state.value.modes.map { mode ->
            when {
                mode.id == modeId -> mode.copy(nfcTagId = tagId)
                mode.nfcTagId == tagId -> mode.copy(nfcTagId = null)
                else -> mode
            }
        }
        viewModelScope.launch { modesStore.replaceAll(next) }
    }

    fun unbindTag(modeId: String) {
        val next = state.value.modes.map { if (it.id == modeId) it.copy(nfcTagId = null) else it }
        viewModelScope.launch { modesStore.replaceAll(next) }
    }

    private fun minutes(): Flow<Unit> = flow {
        while (true) {
            emit(Unit)
            delay(MINUTE_MS - System.currentTimeMillis() % MINUTE_MS)
        }
    }

    private companion object {
        const val MINUTE_MS: Long = 60_000L
        const val MINUTES_PER_HOUR: Int = 60
        const val STOP_TIMEOUT_MS: Long = 5_000L
    }
}

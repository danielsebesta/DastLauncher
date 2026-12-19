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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.UUID
import javax.inject.Inject

/** Everything the modes list and editor render. [active] always says why, so a pin is never mysterious. */
data class ModesUiState(
    val modes: List<LauncherMode> = emptyList(),
    val manualModeId: String? = null,
    val active: ActiveMode = ActiveMode(null, dev.sebesta.dastlauncher.core.model.ModeActivation.None),
    val nfcAvailable: Boolean = false,
) {
    val canAddMode: Boolean get() = ModeEditorRules.canAddMode(modes.size)
}

/**
 * Modes settings state. Storage goes through [ModesStore] (codec boundary:
 * Private Space never stored) and the pin through [ModesOverrideStore]
 * (never backed up). The clock is a seam so schedule summaries are
 * testable; home re-evaluates on start and at the boundary alarm, this
 * screen only displays.
 */
@HiltViewModel
class ModesViewModel @Inject constructor(
    private val modesStore: ModesStore,
    private val overrideStore: ModesOverrideStore,
) : ViewModel() {
    /** Set by the screen from the platform capability; devices without NFC hide the row entirely. */
    var nfcAvailable: Boolean = false

    val state: StateFlow<ModesUiState> = modesStore.modes
        .withManualOverride(overrideStore.manualModeId)
        .map { restored ->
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
                nfcAvailable = nfcAvailable,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), ModesUiState())

    /** Creates a blank mode and returns its id for the editor, or null at the 16-mode cap. */
    fun addMode(onCreated: (String) -> Unit) {
        val current = state.value
        if (!current.canAddMode) return
        val mode = LauncherMode(id = UUID.randomUUID().toString(), name = "")
        viewModelScope.launch {
            // The editor names it before save; an unnamed mode is dropped by
            // the codec, so creation only hands the editor a draft id and
            // saveMode persists it. Nothing is stored yet.
            onCreated(mode.id)
        }
    }

    /** Saves [mode] in place (or appends a new one), through the codec boundary. */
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

    /**
     * Deletes [modeId]. Deleting the pinned mode returns to automatic;
     * confirmation policy is [ModeEditorRules.deleteNeedsConfirmation],
     * applied by the screen before calling this.
     */
    fun deleteMode(modeId: String) {
        val current = state.value
        viewModelScope.launch {
            modesStore.replaceAll(current.modes.filterNot { it.id == modeId })
            val override = ModeEditorRules.overrideAfterDelete(current.manualModeId, modeId)
            if (override != current.manualModeId) overrideStore.setManualModeId(override)
        }
    }

    /** Pins [modeId] until Automatic is chosen (D10), or returns to automatic when null. */
    fun setManualMode(modeId: String?) {
        viewModelScope.launch { overrideStore.setManualModeId(modeId) }
    }

    /** Binds [tagId] to [modeId], unbinding it from any other mode (the codec also enforces one binding). */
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

    private companion object {
        const val MINUTES_PER_HOUR: Int = 60
        const val STOP_TIMEOUT_MS: Long = 5_000L
    }
}

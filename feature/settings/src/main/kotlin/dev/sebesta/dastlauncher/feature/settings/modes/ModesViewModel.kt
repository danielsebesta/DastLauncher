package dev.sebesta.dastlauncher.feature.settings.modes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.common.DoNotDisturbSource
import dev.sebesta.dastlauncher.core.model.ActiveMode
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.LauncherModes
import dev.sebesta.dastlauncher.core.model.ModeEditorRules
import dev.sebesta.dastlauncher.data.library.ModesStore
import dev.sebesta.dastlauncher.data.library.withManualOverride
import dev.sebesta.dastlauncher.data.settings.ModesOverrideStore
import dev.sebesta.dastlauncher.data.settings.chooseNoMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject

data class ModesUiState(
    val modes: List<LauncherMode> = emptyList(),
    val manualModeId: String? = null,
    val active: ActiveMode = ActiveMode(null, dev.sebesta.dastlauncher.core.model.ModeActivation.None),
    val nfcAvailable: Boolean = false,
    val isLoaded: Boolean = true,
) {
    val showsIntro: Boolean get() = isLoaded && modes.isEmpty()

    val canAddMode: Boolean get() = ModeEditorRules.canAddMode(modes.size)
}

@HiltViewModel
class ModesViewModel @Inject constructor(
    private val modesStore: ModesStore,
    private val overrideStore: ModesOverrideStore,
    doNotDisturb: DoNotDisturbSource = DoNotDisturbSource.AlwaysOff,
) : ViewModel() {
    val state: StateFlow<ModesUiState> =
        combine(
            modesStore.modes.withManualOverride(overrideStore.manualModeId),
            doNotDisturb.doNotDisturbOn,
            minutes(),
        ) { restored, doNotDisturbOn, _ ->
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
                    doNotDisturbOn = doNotDisturbOn,
                ),
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), ModesUiState(isLoaded = false))

    fun saveMode(mode: LauncherMode) {
        if (!ModeEditorRules.isSaveableName(mode.name)) return
        viewModelScope.launch {
            val current = loadedState().modes.map { it.withoutTriggersOf(mode) }
            val next = if (current.any { it.id == mode.id }) {
                current.map { if (it.id == mode.id) mode else it }
            } else {
                current + mode
            }
            modesStore.replaceAll(next)
            restartNoMode(next)
        }
    }

    fun deleteMode(modeId: String) {
        viewModelScope.launch {
            val current = loadedState()
            val next = current.modes.filterNot { it.id == modeId }
            modesStore.replaceAll(next)
            restartNoMode(next)
            val override = ModeEditorRules.overrideAfterDelete(current.manualModeId, modeId)
            if (override != current.manualModeId) overrideStore.setManualModeId(override)
        }
    }

    fun setManualMode(modeId: String?) {
        viewModelScope.launch {
            if (modeId == LauncherModes.NO_MODE) {
                overrideStore.chooseNoMode(loadedState().modes)
            } else {
                overrideStore.setManualModeId(modeId)
            }
        }
    }

    private suspend fun restartNoMode(modes: List<LauncherMode>) {
        if (overrideStore.manualModeId.first() == LauncherModes.NO_MODE) overrideStore.chooseNoMode(modes)
    }

    private suspend fun loadedState(): ModesUiState = state.first { it.isLoaded }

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

private fun LauncherMode.withoutTriggersOf(other: LauncherMode): LauncherMode =
    if (id == other.id) {
        this
    } else {
        copy(
            nfcTagId = nfcTagId.takeIf { it != other.nfcTagId },
            followsDoNotDisturb = followsDoNotDisturb && !other.followsDoNotDisturb,
        )
    }

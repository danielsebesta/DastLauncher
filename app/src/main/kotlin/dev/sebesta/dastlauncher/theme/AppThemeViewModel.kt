package dev.sebesta.dastlauncher.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.data.library.ActiveFocusMode
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AppThemeViewModel @Inject constructor(
    settings: SettingsRepository,
    focusMode: ActiveFocusMode,
) : ViewModel() {
    val appearance: StateFlow<AppearanceSettings> = settings.appearance.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AppearanceSettings(),
    )

    val monochrome: StateFlow<Boolean> = focusMode.mode
        .map { it?.monochrome == true }
        .stateIn(viewModelScope, SharingStarted.Eagerly, focusMode.mode.value?.monochrome == true)
}

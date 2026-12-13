package dev.sebesta.dastlauncher.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** The stored appearance and font choice, as the theme needs them. Eager, so the first frame is already themed. */
@HiltViewModel
class AppThemeViewModel @Inject constructor(
    settings: SettingsRepository,
    launcherSettings: LauncherSettingsStore,
) : ViewModel() {
    val appearance: StateFlow<AppearanceSettings> = settings.appearance.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AppearanceSettings(),
    )

    val useSystemFont: StateFlow<Boolean> = launcherSettings.useSystemFont.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = false,
    )
}

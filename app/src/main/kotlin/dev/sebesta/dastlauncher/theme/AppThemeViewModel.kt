package dev.sebesta.dastlauncher.theme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.data.settings.AppearanceSettings
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * The stored appearance, as the theme needs it, font choice included: [AppearanceSettings] is the single read
 * model for appearance, so the theme never reads the font choice from the store separately. Eager, so the first
 * frame is already themed.
 */
@HiltViewModel
class AppThemeViewModel @Inject constructor(settings: SettingsRepository) : ViewModel() {
    val appearance: StateFlow<AppearanceSettings> = settings.appearance.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AppearanceSettings(),
    )
}

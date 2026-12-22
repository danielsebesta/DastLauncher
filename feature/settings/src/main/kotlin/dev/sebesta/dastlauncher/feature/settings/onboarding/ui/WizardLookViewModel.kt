package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class WizardLookViewModel @Inject constructor(
    samples: SampleApps,
    private val settings: SettingsRepository,
) : ViewModel() {
    val apps: StateFlow<List<AppEntry>> = samples.apps.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val shape: StateFlow<AppIconShape> = settings.appearance
        .map { it.iconShape }
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppIconShape.System)

    fun choose(shape: AppIconShape) {
        viewModelScope.launch { settings.setIconShape(shape) }
    }
}

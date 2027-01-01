package dev.sebesta.dastlauncher.feature.settings.modes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.common.StopSharingAfterLastSubscriber
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
internal class ModeAppsViewModel @Inject constructor(appIndex: AppIndexRepository) : ViewModel() {
    val apps: StateFlow<List<ModeAppOption>> = appIndex.index
        .map { index -> index.sections.flatMap { it.entries }.modeAppOptions() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(StopSharingAfterLastSubscriber), emptyList())
}

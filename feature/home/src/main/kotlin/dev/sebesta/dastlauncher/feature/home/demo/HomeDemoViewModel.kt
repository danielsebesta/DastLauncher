package dev.sebesta.dastlauncher.feature.home.demo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.take
import javax.inject.Inject

@HiltViewModel
class HomeDemoViewModel @Inject internal constructor(appIndex: AppIndexRepository) : ViewModel() {
    internal val sections: StateFlow<List<HomeDemoSection>> = appIndex.index
        .filter { it.status == AppIndexStatus.Ready }
        .take(1)
        .map(HomeDemoSections::of)
        .stateIn(viewModelScope, SharingStarted.Eagerly, HomeDemoSections.Letters)
}

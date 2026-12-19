package dev.sebesta.dastlauncher.icons

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.datastore.LauncherSettingsStore
import dev.sebesta.dastlauncher.core.designsystem.shape.AppIconShape
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.icons.AppIconLoader
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IconsViewModel @Inject constructor(
    appIndex: AppIndexRepository,
    val loader: AppIconLoader,
    settings: LauncherSettingsStore,
) : ViewModel() {
    val shape: StateFlow<AppIconShape> = settings.iconShape
        .map(AppIconShape::fromKey)
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppIconShape.System)

    init {
        viewModelScope.launch {
            appIndex.packageChanges.collect { change -> loader.invalidatePackage(change.packageName) }
        }
    }
}

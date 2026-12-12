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

/**
 * Holds the icon loader that every screen draws with and the shape it is cut to, and keeps the loader honest: when
 * the app index reads a package again because it was updated or changed, the icons of that package are forgotten
 * (app index spec rule 4, icon pack spec).
 */
@HiltViewModel
class IconsViewModel @Inject constructor(
    appIndex: AppIndexRepository,
    val loader: AppIconLoader,
    settings: LauncherSettingsStore,
) : ViewModel() {
    /** The shape the user chose for app icons; the device's own mask until it is read, and when none is chosen. */
    val shape: StateFlow<AppIconShape> = settings.iconShape
        .map(AppIconShape::fromKey)
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppIconShape.System)

    init {
        viewModelScope.launch {
            appIndex.packageChanges.collect { change -> loader.invalidatePackage(change.packageName) }
        }
    }
}

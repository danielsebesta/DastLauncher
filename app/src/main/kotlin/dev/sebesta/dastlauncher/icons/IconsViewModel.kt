package dev.sebesta.dastlauncher.icons

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.icons.AppIconLoader
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Holds the icon loader that every screen draws with and keeps it honest: when the app index reads a package again
 * because it was updated or changed, the icons of that package are forgotten (app index spec rule 4, icon pack spec).
 */
@HiltViewModel
class IconsViewModel @Inject constructor(
    appIndex: AppIndexRepository,
    val loader: AppIconLoader,
) : ViewModel() {
    init {
        viewModelScope.launch {
            appIndex.packageChanges.collect { change -> loader.invalidatePackage(change.packageName) }
        }
    }
}

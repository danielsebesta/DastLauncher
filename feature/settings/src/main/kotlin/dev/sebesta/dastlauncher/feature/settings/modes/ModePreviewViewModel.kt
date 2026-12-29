package dev.sebesta.dastlauncher.feature.settings.modes

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.sebesta.dastlauncher.core.datastore.HomeSettingsStore
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.ui.modes.ModePreviewSource
import dev.sebesta.dastlauncher.data.apps.AppIndexRepository
import dev.sebesta.dastlauncher.data.library.FavouriteItem
import dev.sebesta.dastlauncher.data.library.LibraryStore
import dev.sebesta.dastlauncher.data.settings.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import dev.sebesta.dastlauncher.data.library.ProfileKind as LibraryProfile

@HiltViewModel
internal class ModePreviewViewModel @Inject constructor(
    index: AppIndexRepository,
    library: LibraryStore,
    settings: SettingsRepository,
    home: HomeSettingsStore,
) : ViewModel() {
    val source = combine(index.index, library.favourites, settings.home, home.settings) { apps, saved, prefs, look ->
        if (apps.status == AppIndexStatus.Loading) return@combine null
        ModePreviewSource(
            entries = apps.entries,
            favourites = saved.filterIsInstance<FavouriteItem.App>().mapNotNull { it.previewEntry() },
            showLabels = prefs.showFavouriteLabels,
            dimPercent = look.homeDimPercent,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(replayExpirationMillis = 0), null)
}

private fun FavouriteItem.App.previewEntry(): ModeEntry? {
    val profile = when (key.profile) {
        LibraryProfile.Personal -> ProfileKind.Personal
        LibraryProfile.Work -> ProfileKind.Work
        LibraryProfile.Private -> return null
    }
    return ModeEntry(key.packageName, key.activityClass, profile)
}

@Composable
internal fun previewSource(viewModel: ModePreviewViewModel = hiltViewModel()): ModePreviewSource? =
    viewModel.source.collectAsStateWithLifecycle().value

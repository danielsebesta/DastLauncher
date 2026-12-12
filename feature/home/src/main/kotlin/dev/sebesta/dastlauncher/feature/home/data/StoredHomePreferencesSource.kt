package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.datastore.HomeSettingsStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** The stored home settings over the defaults of the settings that have no stored value yet. */
@Singleton
internal class StoredHomePreferencesSource @Inject constructor(store: HomeSettingsStore) : HomePreferencesSource {
    override val preferences: Flow<HomePreferences> = store.settings.map { settings ->
        HomePreferences(
            showAlphabetOnHome = settings.showAlphabetOnHome,
            homeDimPercent = settings.homeDimPercent,
            actionButtonTap = settings.actionButtonTap,
            actionButtonSwipeUp = settings.actionButtonSwipeUp,
        )
    }
}

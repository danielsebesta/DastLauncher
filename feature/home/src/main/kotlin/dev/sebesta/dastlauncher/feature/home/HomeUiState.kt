package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.Immutable
import dev.sebesta.dastlauncher.feature.home.data.AppSection
import dev.sebesta.dastlauncher.feature.home.data.HomeApp
import dev.sebesta.dastlauncher.feature.home.data.HomePreferences
import dev.sebesta.dastlauncher.feature.home.list.ListLayerState

sealed interface HomeUiState {
    data object Loading : HomeUiState

    data object Failed : HomeUiState

    @Immutable
    data class Ready(
        val favourites: List<HomeApp>,
        val sections: List<AppSection>,
        val layer: ListLayerState = ListLayerState.Home,
        val preferences: HomePreferences = HomePreferences(),
        /** Whether the system caps how much of the rail it will shield from the back gesture (spec section 6). */
        val exclusionLimited: Boolean = false,
        val optionsFor: HomeApp? = null,
        val message: HomeMessage? = null,
    ) : HomeUiState
}

sealed interface HomeMessage {
    data class AppUnavailable(val label: String) : HomeMessage
}

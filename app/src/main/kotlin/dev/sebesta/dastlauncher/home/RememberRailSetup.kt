package dev.sebesta.dastlauncher.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.core.ui.rail.RailSetup
import dev.sebesta.dastlauncher.feature.home.HomeUiState
import dev.sebesta.dastlauncher.feature.home.HomeViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.map

@Composable
internal fun rememberRailSetup(homeViewModel: HomeViewModel): RailSetup {
    val setups = remember(homeViewModel) {
        homeViewModel.uiState
            .filterIsInstance<HomeUiState.Ready>()
            .map { it.preferences }
            .map { RailSetup(it.thumbSide, it.tickPerLetter, it.railFollowsFinger, it.railSize) }
            .distinctUntilChanged()
    }
    val setup by setups.collectAsStateWithLifecycle(RailSetup())
    return setup
}

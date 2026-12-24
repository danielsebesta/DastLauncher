package dev.sebesta.dastlauncher.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.core.ui.rail.RailSetup
import dev.sebesta.dastlauncher.core.ui.rail.railLayout
import dev.sebesta.dastlauncher.core.ui.rail.railWindow
import dev.sebesta.dastlauncher.feature.home.rail.railEntries
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.map

@Composable
fun rememberHomeRailSetup(viewModel: HomeViewModel): RailSetup? {
    val sources = remember(viewModel) {
        viewModel.uiState
            .filterIsInstance<HomeUiState.Ready>()
            .map { railEntries(it.sections) to it.preferences }
            .distinctUntilChanged()
    }
    val source by sources.collectAsStateWithLifecycle(null)
    val size = LocalWindowInfo.current.containerSize
    val window = railWindow(size.width.toFloat(), size.height.toFloat())
    val density = LocalDensity.current
    return remember(source, window, density) {
        source?.let { (entries, preferences) ->
            RailSetup(
                entries = entries,
                layout = density.railLayout(
                    window = window,
                    entryCount = entries.size,
                    touchWidth = preferences.touchWidthDp.dp,
                    thumbSide = preferences.thumbSide,
                    look = preferences.railLook,
                ),
                ticks = preferences.tickPerLetter,
            )
        }
    }
}

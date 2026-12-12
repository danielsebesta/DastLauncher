package dev.sebesta.dastlauncher.home

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.core.ui.ProvideAppIconLoader
import dev.sebesta.dastlauncher.data.homerole.RequestHomeRole
import dev.sebesta.dastlauncher.feature.search.SearchRoute
import dev.sebesta.dastlauncher.icons.IconsViewModel
import dev.sebesta.dastlauncher.feature.home.HomeRoute as FeatureHomeRoute

@Composable
fun HomeRoute(viewModel: HomeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // The result is not needed: closing the system dialog resumes this screen, which reads the role again.
    val homeRoleRequest = rememberLauncherForActivityResult(RequestHomeRole()) {}
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshHomeRole()
    }

    if (uiState == HomeUiState.HomeRoleHeld) {
        HomeAndSearch()
    } else {
        HomeScreen(
            uiState = uiState,
            onEvent = { event ->
                when (event) {
                    HomeEvent.RequestHomeRole -> homeRoleRequest.launch(Unit)
                }
            },
        )
    }
}

/** The home surface with the icon loader every row draws with, and search above it. */
@Composable
private fun HomeAndSearch(icons: IconsViewModel = hiltViewModel()) {
    ProvideAppIconLoader(icons.loader) {
        HomeWithSearch(
            home = { onOpenSearch, modifier -> FeatureHomeRoute(onOpenSearch = onOpenSearch, modifier = modifier) },
            search = { onClose -> SearchRoute(onClose = onClose) },
        )
    }
}

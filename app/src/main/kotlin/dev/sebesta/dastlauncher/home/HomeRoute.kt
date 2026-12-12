package dev.sebesta.dastlauncher.home

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.data.homerole.RequestHomeRole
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
        FeatureHomeRoute()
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

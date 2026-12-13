package dev.sebesta.dastlauncher.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Settings with its view model: the screen the app opens from the "Settings" row on home.
 *
 * @param onOpenHomeSettings called by the "Home screen app" rows. The host opens the system's default-home-app page,
 *   where the user can hand the role to another launcher (settings spec rule 12).
 * @param onOpenAppInfo called by the "App info" row. The host opens the system's page for DastLauncher.
 * @param onOpenLink called by the About links. The host hands the address to the browser.
 */
@Composable
fun SettingsRoute(
    onOpenHomeSettings: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onOpenLink: (SettingsLink) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onEvent(SettingsEvent.Resumed) }

    val currentOnOpenHomeSettings by rememberUpdatedState(onOpenHomeSettings)
    val currentOnOpenAppInfo by rememberUpdatedState(onOpenAppInfo)
    val currentOnOpenLink by rememberUpdatedState(onOpenLink)
    SettingsScreen(
        state = uiState,
        onEvent = { event ->
            when (event) {
                SettingsEvent.OpenHomeSettingsRequested -> currentOnOpenHomeSettings()
                SettingsEvent.OpenAppInfoRequested -> currentOnOpenAppInfo()
                is SettingsEvent.OpenLinkRequested -> currentOnOpenLink(event.link)
                else -> viewModel.onEvent(event)
            }
        },
        modifier = modifier,
    )
}

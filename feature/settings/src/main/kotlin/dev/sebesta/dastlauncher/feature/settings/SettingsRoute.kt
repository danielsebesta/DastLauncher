package dev.sebesta.dastlauncher.feature.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.feature.glance.GlanceEvent
import dev.sebesta.dastlauncher.feature.glance.GlanceViewModel

/**
 * Settings with its view model: the screen the app opens from the "Settings" row on home.
 *
 * @param onOpenHomeSettings called by the "Home screen app" rows. The host opens the system's default-home-app page,
 *   where the user can hand the role to another launcher (settings spec rule 12).
 * @param onOpenAppInfo called by the "App info" row. The host opens the system's page for DastLauncher.
 * @param onOpenLink called by the About links. The host hands the address to the browser.
 * @param onOpenAccessibilitySettings called by the gestures page's lock service rows. The host opens the
 *   system's accessibility settings, where the user turns the lock service on or off themselves.
 */
@Composable
fun SettingsRoute(
    onOpenHomeSettings: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onOpenLink: (SettingsLink) -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
    glanceViewModel: GlanceViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val glanceState by glanceViewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onEvent(SettingsEvent.Resumed) }

    val fontPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.onEvent(SettingsEvent.FontFileChosen(uri))
    }

    val currentOnOpenHomeSettings by rememberUpdatedState(onOpenHomeSettings)
    val currentOnOpenAppInfo by rememberUpdatedState(onOpenAppInfo)
    val currentOnOpenLink by rememberUpdatedState(onOpenLink)
    val currentOnOpenAccessibilitySettings by rememberUpdatedState(onOpenAccessibilitySettings)
    SettingsScreen(
        state = uiState,
        onEvent = { event ->
            when (event) {
                SettingsEvent.OpenHomeSettingsRequested -> currentOnOpenHomeSettings()

                SettingsEvent.OpenAppInfoRequested -> currentOnOpenAppInfo()

                is SettingsEvent.OpenLinkRequested -> currentOnOpenLink(event.link)

                SettingsEvent.OpenAccessibilitySettingsRequested -> currentOnOpenAccessibilitySettings()

                SettingsEvent.FontFilePickRequested -> runCatching {
                    fontPicker.launch(FONT_MIME_TYPES)
                }.onFailure {
                    viewModel.onEvent(SettingsEvent.FontPickerUnavailable)
                }

                is SettingsEvent.GlanceClockStyleSelected ->
                    glanceViewModel.onEvent(GlanceEvent.ClockStyleChanged(event.style))

                else -> viewModel.onEvent(event)
            }
        },
        onLoadIconPackPreview = viewModel::loadIconPackPreview,
        clockStyle = glanceState.clockStyle,
        clockTapAction = glanceState.clockTapAction,
        dateTapAction = glanceState.dateTapAction,
        modifier = modifier,
    )
}

/** The document picker's offered types for a font file; the store still validates whatever comes back. */
private val FONT_MIME_TYPES = arrayOf(
    "font/ttf",
    "font/otf",
    "application/x-font-ttf",
    "application/x-font-opentype",
    "application/octet-stream",
)

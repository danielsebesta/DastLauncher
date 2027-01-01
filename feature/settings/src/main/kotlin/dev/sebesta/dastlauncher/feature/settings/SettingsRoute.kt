package dev.sebesta.dastlauncher.feature.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.feature.glance.CalendarPermissionEffect
import dev.sebesta.dastlauncher.feature.glance.GlanceEvent
import dev.sebesta.dastlauncher.feature.glance.GlanceUiState
import dev.sebesta.dastlauncher.feature.glance.GlanceViewModel
import dev.sebesta.dastlauncher.feature.glance.bluetooth.GlanceBluetoothSettings
import dev.sebesta.dastlauncher.feature.glance.clockstyle.GlanceClockStylePicker
import dev.sebesta.dastlauncher.feature.glance.steps.StepsPermissionEffect
import dev.sebesta.dastlauncher.feature.settings.whatsnew.WhatsNewSheet
import dev.sebesta.dastlauncher.feature.settings.whatsnew.WhatsNewViewModel
import kotlinx.coroutines.launch

@Composable
fun SettingsRoute(
    onOpenHomeSettings: () -> Unit,
    onTryHome: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onOpenLink: (SettingsLink) -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenGuide: () -> Unit,
    onRestart: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
    glanceViewModel: GlanceViewModel = hiltViewModel(),
    whatsNewViewModel: WhatsNewViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val glanceState by glanceViewModel.uiState.collectAsStateWithLifecycle()
    val whatsNew by whatsNewViewModel.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onEvent(SettingsEvent.Resumed) }

    val fontPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.onEvent(SettingsEvent.FontFileChosen(uri))
    }

    val currentOnOpenHomeSettings by rememberUpdatedState(onOpenHomeSettings)
    val currentOnTryHome by rememberUpdatedState(onTryHome)
    val currentOnOpenAppInfo by rememberUpdatedState(onOpenAppInfo)
    val currentOnOpenLink by rememberUpdatedState(onOpenLink)
    val currentOnOpenAccessibilitySettings by rememberUpdatedState(onOpenAccessibilitySettings)
    val currentOnOpenGuide by rememberUpdatedState(onOpenGuide)
    val scope = rememberCoroutineScope()
    val currentOnRestart by rememberUpdatedState(onRestart)
    var choosingClockStyle by rememberSaveable { mutableStateOf(false) }
    SettingsScreen(
        state = uiState.withHeader(glanceState),
        onEvent = { event ->
            when (event) {
                is SettingsEvent.HomeAppEvent -> event.open(currentOnOpenHomeSettings, currentOnTryHome)

                SettingsEvent.OpenAppInfoRequested -> currentOnOpenAppInfo()

                SettingsEvent.GuideRequested -> currentOnOpenGuide()

                is SettingsEvent.OpenLinkRequested -> currentOnOpenLink(event.link)

                SettingsEvent.RestartRequested -> scope.launch {
                    viewModel.awaitSaves()
                    currentOnRestart()
                }

                SettingsEvent.ClockStyleRequested -> choosingClockStyle = true

                SettingsEvent.WhatsNewRequested -> whatsNewViewModel.showAll()

                SettingsEvent.OpenAccessibilitySettingsRequested -> currentOnOpenAccessibilitySettings()

                SettingsEvent.FontFilePickRequested -> runCatching {
                    fontPicker.launch(FONT_MIME_TYPES)
                }.onFailure {
                    viewModel.onEvent(SettingsEvent.FontPickerUnavailable)
                }

                else -> event.glanceEvent()?.let(glanceViewModel::onEvent) ?: viewModel.onEvent(event)
            }
        },
        onLoadIconPackPreview = viewModel::loadIconPackPreview,
        clockStyle = glanceState.clockStyle,
        clockTapAction = glanceState.clockTapAction,
        dateTapAction = glanceState.dateTapAction,
        bluetooth = glanceState.bluetooth,
        weather = glanceState.weatherSettings,
        modifier = modifier,
    )
    GlanceBluetoothSettings(glanceState, glanceViewModel::onEvent)
    GlanceClockStylePicker(
        visible = choosingClockStyle,
        state = glanceState,
        onEvent = glanceViewModel::onEvent,
        onDismiss = { choosingClockStyle = false },
    )
    CalendarPermissionEffect(glanceState.calendarPermissionToAsk, glanceViewModel::onEvent)
    StepsPermissionEffect(glanceState.stepsPermissionToAsk, glanceViewModel::onEvent)
    whatsNew?.let { WhatsNewSheet(it, onClose = whatsNewViewModel::close) }
}

private fun SettingsUiState.withHeader(glance: GlanceUiState): SettingsUiState = withSteps(glance.steps).copy(
    nextEvent = glance.nextEvent,
    batteryPercentage = glance.batteryPercentage,
)

private fun SettingsEvent.HomeAppEvent.open(settings: () -> Unit, trial: () -> Unit) = when (this) {
    SettingsEvent.OpenHomeSettingsRequested -> settings()
    SettingsEvent.TryHomeRequested -> trial()
}

private fun SettingsEvent.glanceEvent(): GlanceEvent? = when (this) {
    SettingsEvent.BluetoothDeviceRequested -> GlanceEvent.BluetoothSheetOpened
    is SettingsEvent.NextEventChanged -> GlanceEvent.NextEventChanged(on)
    is SettingsEvent.BatteryPercentageChanged -> GlanceEvent.BatteryPercentageChanged(on)
    is SettingsEvent.StepsChanged -> GlanceEvent.StepsEnabledChanged(on)
    is SettingsEvent.WeatherEnabledChanged -> GlanceEvent.WeatherEnabledChanged(on)
    is SettingsEvent.WeatherProviderSelected -> GlanceEvent.WeatherProviderChanged(packageName)
    is SettingsEvent.WeatherTokenChanged -> GlanceEvent.WeatherTokenChanged(token)
    is SettingsEvent.WeatherUnitSelected -> GlanceEvent.WeatherUnitChanged(unit)
    else -> null
}

private val FONT_MIME_TYPES = arrayOf(
    "font/ttf",
    "font/otf",
    "application/x-font-ttf",
    "application/x-font-opentype",
    "application/octet-stream",
)

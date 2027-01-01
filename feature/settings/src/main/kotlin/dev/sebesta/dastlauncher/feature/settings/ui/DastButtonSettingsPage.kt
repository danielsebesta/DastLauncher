package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.RetainedSheet
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.data.settings.DastButtonAction
import dev.sebesta.dastlauncher.data.settings.DastButtonSlot
import dev.sebesta.dastlauncher.data.settings.get
import dev.sebesta.dastlauncher.data.settings.with
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import dev.sebesta.dastlauncher.feature.settings.ui.gesturedemo.DastButtonDemo
import dev.sebesta.dastlauncher.feature.settings.ui.gesturedemo.GestureDemoRow

@Composable
internal fun DastButtonSettingsPage(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var choosing by rememberSaveable { mutableStateOf<DastButtonSlot?>(null) }
    SettingsPageColumn(modifier = modifier) {
        GestureDemoRow(SearchableSetting.DastButtonDemo) {
            DastButtonDemo(
                button = state.home.dastButton,
                apps = state.gestureAppOptions,
                lockServiceEnabled = state.lockServiceEnabled,
            )
        }
        DastButtonSettingsGroup(
            state = state,
            onEvent = onEvent,
            enabled = !state.isLoading,
            onChoose = { choosing = it },
        )
    }
    DastButtonDialogs(
        state = state,
        choosing = choosing,
        onChoosing = { choosing = it },
        onEvent = onEvent,
    )
}

@Composable
private fun DastButtonDialogs(
    state: SettingsUiState,
    choosing: DastButtonSlot?,
    onChoosing: (DastButtonSlot?) -> Unit,
    onEvent: (SettingsEvent) -> Unit,
) {
    var pickingAppFor by rememberSaveable { mutableStateOf<DastButtonSlot?>(null) }
    var explainingLock by rememberSaveable { mutableStateOf(false) }
    val button = state.home.dastButton
    fun choose(target: DastButtonSlot, action: DastButtonAction) {
        onEvent(SettingsEvent.DastButtonChanged(button.with(target, action)))
    }
    RetainedSheet(choosing) { target ->
        DastButtonActionSheet(
            target = target,
            selected = button[target],
            lockServiceEnabled = state.lockServiceEnabled,
            onSelect = { choice ->
                onChoosing(null)
                when (choice) {
                    DastButtonChoice.App -> pickingAppFor = target

                    is DastButtonChoice.Fixed -> {
                        choose(target, choice.action)
                        explainingLock = choice.needsLockService(state.lockServiceEnabled)
                    }
                }
            },
            onDismiss = { onChoosing(null) },
        )
    }
    pickingAppFor?.let { target ->
        AppPickerDialog(
            options = state.gestureAppOptions,
            onSelect = { option ->
                pickingAppFor = null
                choose(
                    target,
                    DastButtonAction.OpenApp(
                        GestureAction.OpenApp(option.packageName, option.activityName, option.profile),
                    ),
                )
            },
            onDismiss = { pickingAppFor = null },
        )
    }
    RetainedSheet(visible = explainingLock) {
        LockDisclosureSheet(
            onContinue = {
                explainingLock = false
                onEvent(SettingsEvent.OpenAccessibilitySettingsRequested)
            },
            onDismiss = { explainingLock = false },
        )
    }
}

private fun DastButtonChoice.Fixed.needsLockService(lockServiceEnabled: Boolean): Boolean =
    action == DastButtonAction.LockScreen && !lockServiceEnabled

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun DastButtonSettingsPagePreview() {
    DastLauncherTheme { DastButtonSettingsPage(state = SettingsPreviewData.dastButton, onEvent = {}) }
}

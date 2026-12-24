package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsValueRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import dev.sebesta.dastlauncher.feature.settings.search.searchEntry

@Composable
internal fun GesturesSettingsPage(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var choosing by rememberSaveable { mutableStateOf<ConfigurableGesture?>(null) }
    var pickingAppFor by rememberSaveable { mutableStateOf<ConfigurableGesture?>(null) }
    var showDisclosure by rememberSaveable { mutableStateOf(false) }
    var confirmingReset by rememberSaveable { mutableStateOf(false) }
    GesturesSettingsList(
        state = state,
        onEvent = onEvent,
        onChoose = { choosing = it },
        onShowDisclosure = { showDisclosure = true },
        onReset = { confirmingReset = true },
        modifier = modifier,
    )
    if (confirmingReset) {
        DestructiveConfirmDialog(
            title = stringResource(R.string.settings_gestures_reset_title),
            body = stringResource(R.string.settings_gestures_reset_body),
            confirmLabel = stringResource(R.string.settings_gestures_reset_confirm),
            onConfirm = {
                confirmingReset = false
                onEvent(SettingsEvent.GesturesResetRequested)
            },
            onDismiss = { confirmingReset = false },
        )
    }
    GestureDialogHost(
        state = state,
        onEvent = onEvent,
        choosing = choosing,
        pickingAppFor = pickingAppFor,
        showDisclosure = showDisclosure,
        onChoosing = { choosing = it },
        onPickingAppFor = { pickingAppFor = it },
        onShowDisclosure = { showDisclosure = it },
    )
}

@Composable
private fun GesturesSettingsList(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    onChoose: (ConfigurableGesture) -> Unit,
    onShowDisclosure: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val enabled = !state.isLoading
    SettingsPageColumn(modifier = modifier) {
        GestureBindingGroup(
            heading = stringResource(R.string.settings_gesture_group_home),
            gestures = HomeGestures,
            state = state,
            enabled = enabled,
            onChoose = onChoose,
        )
        GestureBindingGroup(
            heading = stringResource(R.string.settings_gesture_group_rows),
            gestures = listOf(rowSwipeRight(state.home.thumbSide), rowSwipeLeft(state.home.thumbSide)),
            state = state,
            enabled = enabled,
            onChoose = onChoose,
        )
        SettingsGroup(stringResource(R.string.settings_gesture_group_other)) {
            SettingsCardGroup {
                setting(SearchableSetting.LockService) {
                    LockStatusRow(state, enabled) {
                        if (state.lockServiceEnabled) {
                            onEvent(SettingsEvent.OpenAccessibilitySettingsRequested)
                        } else {
                            onShowDisclosure()
                        }
                    }
                }
                setting(SearchableSetting.ResetGestures) {
                    SettingsNavigationRow(
                        title = stringResource(R.string.settings_gestures_reset),
                        onClick = onReset,
                        enabled = enabled,
                        destructive = true,
                    )
                }
            }
        }
    }
}

@Composable
private fun GestureBindingGroup(
    heading: String,
    gestures: List<ConfigurableGesture>,
    state: SettingsUiState,
    enabled: Boolean,
    onChoose: (ConfigurableGesture) -> Unit,
) {
    SettingsGroup(heading) {
        SettingsCardGroup {
            gestures.forEach { gesture ->
                setting(gesture.searchEntry(state.home.thumbSide)) {
                    BindingRow(state, gesture, enabled) { onChoose(gesture) }
                }
            }
        }
    }
}

@Composable
private fun GestureDialogHost(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    choosing: ConfigurableGesture?,
    pickingAppFor: ConfigurableGesture?,
    showDisclosure: Boolean,
    onChoosing: (ConfigurableGesture?) -> Unit,
    onPickingAppFor: (ConfigurableGesture?) -> Unit,
    onShowDisclosure: (Boolean) -> Unit,
) {
    choosing?.let { gesture ->
        ActionPickerDialog(
            state = state,
            gesture = gesture,
            onSelect = { outcome ->
                onChoosing(null)
                when (outcome) {
                    GestureChoice.OpenApp -> onPickingAppFor(gesture)

                    is GestureChoice.Fixed -> {
                        onEvent(
                            SettingsEvent.GestureActionSelected(
                                gesture,
                                outcome.action,
                            ),
                        )
                        if (outcome.action == GestureAction.LockScreen && !state.lockServiceEnabled) {
                            onShowDisclosure(true)
                        }
                    }
                }
            },
            onDismiss = { onChoosing(null) },
        )
    }
    pickingAppFor?.let { gesture ->
        AppPickerDialog(
            options = state.gestureAppOptions,
            onSelect = { option ->
                onPickingAppFor(null)
                onEvent(
                    SettingsEvent.GestureActionSelected(
                        gesture,
                        GestureAction.OpenApp(option.packageName, option.activityName, option.profile),
                    ),
                )
            },
            onDismiss = { onPickingAppFor(null) },
        )
    }
    if (showDisclosure) {
        ExplanationSheet(onDismiss = { onShowDisclosure(false) }) {
            ExplanationContent(
                title = stringResource(R.string.settings_gesture_lock_disclosure_title),
                body = stringResource(R.string.settings_gesture_lock_disclosure_body),
                continueLabel = stringResource(R.string.settings_gesture_lock_disclosure_continue),
                notNowLabel = stringResource(R.string.settings_gesture_lock_disclosure_not_now),
                onContinue = {
                    onShowDisclosure(false)
                    onEvent(SettingsEvent.OpenAccessibilitySettingsRequested)
                },
                onNotNow = { onShowDisclosure(false) },
            )
        }
    }
}

private val HomeGestures = listOf(
    ConfigurableGesture.SwipeUp,
    ConfigurableGesture.SwipeDown,
    ConfigurableGesture.DoubleTap,
    ConfigurableGesture.LongPress,
    ConfigurableGesture.HomeWhileHome,
)

@Composable
private fun BindingRow(
    state: SettingsUiState,
    gesture: ConfigurableGesture,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val action = state.gestures[gesture]
    val value = when (action) {
        is GestureAction.OpenApp -> state.gestureAppOptions.firstOrNull { option ->
            option.packageName == action.packageName && option.activityName == action.activityName
        }?.label ?: action.packageName

        else -> stringResource(action.labelRes() ?: R.string.settings_action_nothing)
    }
    SettingsValueRow(
        title = stringResource(gesture.label(state.home.thumbSide)),
        value = value,
        onClick = onClick,
        enabled = enabled,
    )
}

@Composable
private fun LockStatusRow(state: SettingsUiState, enabled: Boolean, onClick: () -> Unit) {
    SettingsValueRow(
        title = stringResource(R.string.settings_gesture_lock_service_title),
        value = stringResource(
            if (state.lockServiceEnabled) {
                R.string.settings_gesture_lock_service_on
            } else {
                R.string.settings_gesture_lock_service_off
            },
        ),
        onClick = onClick,
        enabled = enabled,
    )
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun GesturesSettingsPagePreview() {
    DastLauncherTheme { GesturesSettingsPage(state = SettingsPreviewData.gestures, onEvent = {}) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun GesturesSettingsPageServiceOnPreview() {
    DastLauncherTheme {
        GesturesSettingsPage(
            state = SettingsPreviewData.gestures.copy(lockServiceEnabled = true),
            onEvent = {},
        )
    }
}

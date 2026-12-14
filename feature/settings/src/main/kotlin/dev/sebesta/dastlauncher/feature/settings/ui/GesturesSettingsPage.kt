package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsValueRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.feature.settings.GestureAppOption
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsEvent
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewData
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import dev.sebesta.dastlauncher.feature.settings.search.searchEntry

/**
 * The gestures section (gestures spec section 2.6): one row per binding, each opening a picker over the
 * actions that row may run (section 2.5), then the lock service's status and its way into the system
 * settings. The picker table is data, in the shape of mu-launcher's gesture-as-data model (MIT): each
 * gesture names its allowed actions, and "Open an app" continues into the app picker, where the payload
 * is chosen at bind time.
 */
@Composable
internal fun GesturesSettingsPage(
    state: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var choosing by remember { mutableStateOf<ConfigurableGesture?>(null) }
    var pickingAppFor by remember { mutableStateOf<ConfigurableGesture?>(null) }
    var showDisclosure by remember { mutableStateOf(false) }
    GesturesSettingsList(
        state = state,
        onEvent = onEvent,
        onChoose = { choosing = it },
        onShowDisclosure = { showDisclosure = true },
        modifier = modifier,
    )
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
            gestures = RowGestures,
            state = state,
            enabled = enabled,
            onChoose = onChoose,
        )
        GestureLockGroup(
            state = state,
            enabled = enabled,
            onEvent = onEvent,
            onShowDisclosure = onShowDisclosure,
        )
        SettingsCardGroup {
            setting(SearchableSetting.ResetGestures) {
                SettingsNavigationRow(
                    title = stringResource(R.string.settings_gestures_reset),
                    summary = stringResource(R.string.settings_gestures_reset_summary),
                    onClick = { onEvent(SettingsEvent.GesturesResetRequested) },
                    enabled = enabled,
                    showChevron = false,
                )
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
    Column {
        GroupHeader(heading)
        SettingsCardGroup {
            gestures.forEach { gesture ->
                setting(gesture.searchEntry()) {
                    BindingRow(state, gesture, enabled) { onChoose(gesture) }
                }
            }
        }
    }
}

@Composable
private fun GestureLockGroup(
    state: SettingsUiState,
    enabled: Boolean,
    onEvent: (SettingsEvent) -> Unit,
    onShowDisclosure: () -> Unit,
) {
    Column {
        GroupHeader(stringResource(R.string.settings_gesture_lock_service_title))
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
            unindexed {
                LockActionRow(
                    state = state,
                    enabled = enabled,
                    onTurnOn = onShowDisclosure,
                    onOpenSettings = { onEvent(SettingsEvent.OpenAccessibilitySettingsRequested) },
                )
            }
        }
    }
}

@Composable
private fun GestureDialogHost(
    state: SettingsUiState,
    onEvent: (dev.sebesta.dastlauncher.feature.settings.SettingsEvent) -> Unit,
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
                            dev.sebesta.dastlauncher.feature.settings.SettingsEvent.GestureActionSelected(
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
                    dev.sebesta.dastlauncher.feature.settings.SettingsEvent.GestureActionSelected(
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
                    onEvent(dev.sebesta.dastlauncher.feature.settings.SettingsEvent.OpenAccessibilitySettingsRequested)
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

private val RowGestures = listOf(
    ConfigurableGesture.RowSwipeTowardThumb,
    ConfigurableGesture.RowSwipeTowardOther,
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
        title = stringResource(gesture.label()),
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

@Composable
private fun LockActionRow(
    state: SettingsUiState,
    enabled: Boolean,
    onTurnOn: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    if (state.lockServiceEnabled) {
        SettingsNavigationRow(
            title = stringResource(R.string.settings_gesture_lock_service_open_settings),
            summary = stringResource(R.string.settings_gesture_lock_service_summary_on),
            onClick = onOpenSettings,
            enabled = enabled,
        )
    } else {
        SettingsNavigationRow(
            title = stringResource(R.string.settings_gesture_lock_service_turn_on),
            summary = stringResource(R.string.settings_gesture_lock_service_summary_off),
            onClick = onTurnOn,
            enabled = enabled,
        )
    }
}

@Composable
private fun GroupHeader(title: String) {
    Text(
        text = title,
        modifier = Modifier.semantics { heading() }.padding(
            horizontal = Spacing.Large,
            vertical = Spacing.Medium,
        ),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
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

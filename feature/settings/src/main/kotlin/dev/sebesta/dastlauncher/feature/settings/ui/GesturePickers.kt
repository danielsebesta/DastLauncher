package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.gestures.ConfigurableGesture
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.feature.settings.GestureAppOption
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.SettingsUiState

/*
 * The pickers of the gestures page (gestures spec rules 27-28 and section 2.7): the action list for one
 * row, the searchable app picker behind "Open an app", and the lock disclosure. The allowed-actions table
 * is data, in the shape of mu-launcher's gesture-as-data model (MIT).
 */

/** What a row may run (gestures spec rules 21-22); "Open an app" is added by the picker itself. */
internal fun allowedActions(gesture: ConfigurableGesture): List<GestureAction> = when (gesture) {
    ConfigurableGesture.RowSwipeTowardThumb, ConfigurableGesture.RowSwipeTowardOther -> listOf(
        GestureAction.Nothing,
        GestureAction.OpenAppSheet,
        GestureAction.OpenAppInfo,
    )

    else -> listOf(
        GestureAction.Nothing,
        GestureAction.OpenSearch,
        GestureAction.OpenAppList,
        GestureAction.OpenWidgetPage,
        GestureAction.OpenHomeMenu,
        GestureAction.NotificationShade,
        GestureAction.QuickSettings,
        GestureAction.LockScreen,
        GestureAction.OpenSettings,
    )
}

internal sealed interface GestureChoice {
    data class Fixed(val action: GestureAction) : GestureChoice

    data object OpenApp : GestureChoice
}

@Composable
internal fun ActionPickerDialog(
    state: SettingsUiState,
    gesture: ConfigurableGesture,
    onSelect: (GestureChoice) -> Unit,
    onDismiss: () -> Unit,
) {
    val current = state.gestures[gesture]
    val selected: GestureChoice = when (current) {
        is GestureAction.OpenApp -> GestureChoice.OpenApp
        else -> GestureChoice.Fixed(current)
    }
    val needsLockTag = stringResource(R.string.settings_gesture_needs_lock_service)
    val choices = allowedActions(gesture).map { action ->
        val label = stringResource(action.labelRes() ?: R.string.settings_action_nothing)
        val tagged = if (action == GestureAction.LockScreen && !state.lockServiceEnabled) {
            "$label \u00b7 $needsLockTag"
        } else {
            label
        }
        SettingsChoice(GestureChoice.Fixed(action), tagged)
    } + if (gesture == ConfigurableGesture.RowSwipeTowardThumb || gesture == ConfigurableGesture.RowSwipeTowardOther) {
        emptyList()
    } else {
        listOf(SettingsChoice(GestureChoice.OpenApp, stringResource(R.string.settings_action_open_app)))
    }
    SettingsChoiceDialog(
        title = stringResource(gesture.label()),
        choices = choices,
        selected = selected,
        onSelect = onSelect,
        onDismiss = onDismiss,
    )
}

@Composable
internal fun AppPickerDialog(
    options: List<GestureAppOption>,
    onSelect: (GestureAppOption) -> Unit,
    onDismiss: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val needle = query.trim()
    val matches = options.filter { it.label.contains(needle, ignoreCase = true) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_action_open_app)) },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.settings_gesture_app_picker_search)) },
                    singleLine = true,
                )
                if (matches.isEmpty()) {
                    Text(
                        text = stringResource(R.string.settings_gesture_app_picker_no_match),
                        modifier = Modifier.padding(vertical = Spacing.Medium),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = Sizes.AppRowMinHeight * 8)) {
                        items(matches, key = { option ->
                            "${option.packageName}/${option.activityName}/${option.profileSerial}"
                        }) { option ->
                            AppPickerRow(option) { onSelect(option) }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.settings_choice_cancel)) }
        },
    )
}

@Composable
private fun AppPickerRow(option: GestureAppOption, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.MinTouchTarget)
            .selectable(selected = false, role = Role.RadioButton) { onSelect() }
            .padding(horizontal = Spacing.ExtraSmall, vertical = Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(
            id = AppEntryId(
                packageName = option.packageName,
                activityName = option.activityName,
                profileSerial = option.profileSerial,
            ),
            label = option.label,
            size = Sizes.AppIconSmall,
        )
        Text(
            text = option.label,
            modifier = Modifier.padding(start = Spacing.Medium),
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** The section 2.7 disclosure: what the service is, the one thing it does, and that it may be turned off. */
@Composable
internal fun LockDisclosureDialog(onContinue: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_gesture_lock_disclosure_title)) },
        text = { Text(stringResource(R.string.settings_gesture_lock_disclosure_body)) },
        confirmButton = {
            Button(onClick = onContinue) {
                Text(stringResource(R.string.settings_gesture_lock_disclosure_continue))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.settings_gesture_lock_disclosure_not_now))
            }
        },
    )
}

package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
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
        val needsLock = action == GestureAction.LockScreen && !state.lockServiceEnabled
        SettingsChoice(GestureChoice.Fixed(action), label, summary = needsLockTag.takeIf { needsLock })
    } + if (gesture == ConfigurableGesture.RowSwipeTowardThumb || gesture == ConfigurableGesture.RowSwipeTowardOther) {
        emptyList()
    } else {
        listOf(SettingsChoice(GestureChoice.OpenApp, stringResource(R.string.settings_action_open_app)))
    }
    SettingsChoiceDialog(
        title = stringResource(gesture.label(state.home.thumbSide)),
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
    title: String = stringResource(R.string.settings_action_open_app),
    leading: AppPickerLeadingChoice? = null,
) {
    var query by rememberSaveable { mutableStateOf("") }
    val needle = query.trim()
    val matches = options.filter { it.label.contains(needle, ignoreCase = true) }
    val shownLeading = leading?.takeIf { it.label.contains(needle, ignoreCase = true) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.settings_gesture_app_picker_search)) },
                    singleLine = true,
                )
                if (matches.isEmpty() && shownLeading == null) {
                    Text(
                        text = stringResource(R.string.settings_gesture_app_picker_no_match),
                        modifier = Modifier.padding(vertical = Spacing.Medium),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = Sizes.AppRowMinHeight * 8)) {
                        if (shownLeading != null) {
                            item(key = "leading") { AppPickerTextRow(shownLeading) }
                        }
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
private fun AppPickerTextRow(choice: AppPickerLeadingChoice) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.MinTouchTarget)
            .clickable(role = Role.Button, onClick = choice.onSelect)
            .padding(horizontal = Spacing.ExtraSmall, vertical = Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = choice.label,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AppPickerRow(option: GestureAppOption, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.MinTouchTarget)
            .clickable(role = Role.Button, onClick = onSelect)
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

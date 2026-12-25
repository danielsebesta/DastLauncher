package dev.sebesta.dastlauncher.feature.settings.modes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.ModeEditorRules
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsCardGroup
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsGroup
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsPageColumn

@Composable
fun ModeEditorContent(
    draft: LauncherMode,
    onDraftChange: (LauncherMode) -> Unit,
    activeModeId: String?,
    nfcAvailable: Boolean,
    onPickFavourites: () -> Unit,
    onPickHide: () -> Unit,
    onChooseWallpaper: () -> Unit,
    onBindTag: () -> Unit,
    onSave: (LauncherMode) -> Unit,
    onDelete: (LauncherMode) -> Unit,
    modifier: Modifier = Modifier,
    highlight: SearchableSetting? = null,
    canDelete: Boolean = true,
) {
    val update: (LauncherMode) -> Unit = { next -> onDraftChange(ModesNavigation.sanitiseDraft(next)) }
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    SettingsPageColumn(modifier = modifier) {
        ModeNameField(
            name = draft.name,
            onNameChange = { update(draft.copy(name = it.take(LauncherMode.MAX_NAME_LENGTH))) },
            modifier = Modifier.padding(horizontal = Spacing.Large),
        )
        SettingsGroup(stringResource(R.string.settings_mode_group_home)) {
            ModeHomeCards(
                draft = draft,
                highlight = highlight,
                onPickFavourites = onPickFavourites,
                onPickHide = onPickHide,
                onChooseWallpaper = onChooseWallpaper,
                onClearWallpaper = { update(draft.copy(wallpaperRef = null)) },
            )
        }
        SettingsGroup(stringResource(R.string.settings_modes_automatic)) {
            ModeTriggerCards(
                schedule = draft.schedule,
                onScheduleChange = { update(draft.copy(schedule = it)) },
                followsDoNotDisturb = draft.followsDoNotDisturb,
                onFollowDoNotDisturbChange = { update(draft.copy(followsDoNotDisturb = it)) },
            )
        }
        if (nfcAvailable) {
            SettingsGroup(stringResource(R.string.settings_mode_nfc)) {
                ModeNfcCards(
                    bound = draft.nfcTagId != null,
                    highlighted = highlight == SearchableSetting.ModeNfc,
                    onBind = onBindTag,
                    onUnbind = { update(draft.copy(nfcTagId = null)) },
                )
            }
        }
        ModeEditorActions(
            canDelete = canDelete,
            canSave = ModeEditorRules.isSaveableName(draft.name),
            onSave = { onSave(draft.sanitised()) },
            onDelete = {
                if (ModeEditorRules.deleteNeedsConfirmation(draft, activeModeId)) {
                    confirmDelete = true
                } else {
                    onDelete(draft)
                }
            },
        )
    }
    if (confirmDelete) {
        ModeDeleteDialog(
            name = draft.name,
            active = draft.id == activeModeId,
            onConfirm = {
                confirmDelete = false
                onDelete(draft)
            },
            onDismiss = { confirmDelete = false },
        )
    }
}

@Composable
private fun ModeNameField(name: String, onNameChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = name,
        onValueChange = onNameChange,
        label = { Text(stringResource(R.string.settings_mode_name)) },
        singleLine = true,
        supportingText = if (ModeEditorRules.showNameCounter(name)) {
            {
                Text(stringResource(R.string.settings_mode_name_counter, name.length, LauncherMode.MAX_NAME_LENGTH))
            }
        } else {
            null
        },
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun ModeHomeCards(
    draft: LauncherMode,
    highlight: SearchableSetting?,
    onPickFavourites: () -> Unit,
    onPickHide: () -> Unit,
    onChooseWallpaper: () -> Unit,
    onClearWallpaper: () -> Unit,
) {
    SettingsCardGroup {
        unindexed {
            SettingsNavigationRow(
                title = stringResource(R.string.settings_mode_favourites),
                summary = favouritesSummary(draft.favourites.size),
                highlighted = highlight == SearchableSetting.ModeFavourites,
                onClick = onPickFavourites,
            )
        }
        unindexed {
            SettingsNavigationRow(
                title = stringResource(R.string.settings_mode_hidden),
                summary = pluralStringResource(
                    R.plurals.settings_mode_apps_count,
                    draft.hidden.size,
                    draft.hidden.size,
                ),
                highlighted = highlight == SearchableSetting.ModeHidden,
                onClick = onPickHide,
            )
        }
        unindexed {
            val chosen = draft.wallpaperRef != null
            SettingsNavigationRow(
                title = stringResource(R.string.settings_mode_wallpaper),
                summary = stringResource(
                    when {
                        !chosen -> R.string.settings_mode_wallpaper_none
                        ModeWallpaperReturn.isPossible -> R.string.settings_mode_wallpaper_set
                        else -> R.string.settings_mode_wallpaper_stays
                    },
                ),
                highlighted = highlight == SearchableSetting.ModeWallpaper,
                trailingContent = if (chosen) {
                    {
                        RemoveButton(
                            label = stringResource(R.string.settings_mode_wallpaper_clear),
                            onClick = onClearWallpaper,
                        )
                    }
                } else {
                    null
                },
                onClick = onChooseWallpaper,
            )
        }
    }
}

@Composable
private fun favouritesSummary(count: Int): String =
    if (count == 0) {
        stringResource(R.string.settings_mode_favourites_same)
    } else {
        pluralStringResource(R.plurals.settings_mode_apps_count, count, count)
    }

@Composable
private fun ModeNfcCards(bound: Boolean, highlighted: Boolean, onBind: () -> Unit, onUnbind: () -> Unit) {
    SettingsCardGroup {
        unindexed {
            SettingsNavigationRow(
                title = stringResource(
                    if (bound) R.string.settings_mode_nfc_bound else R.string.settings_mode_nfc_bind,
                ),
                summary = if (bound) stringResource(R.string.settings_mode_nfc_replace) else null,
                highlighted = highlighted,
                trailingContent = if (bound) {
                    { RemoveButton(label = stringResource(R.string.settings_mode_nfc_unbind), onClick = onUnbind) }
                } else {
                    null
                },
                onClick = onBind,
            )
        }
    }
}

@Composable
private fun RemoveButton(label: String, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(imageVector = Icons.Outlined.Close, contentDescription = label)
    }
}

@Composable
private fun ModeEditorActions(canDelete: Boolean, canSave: Boolean, onSave: () -> Unit, onDelete: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Small),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.weight(1f)) {
            if (canDelete) {
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text(stringResource(R.string.settings_mode_delete)) }
            }
        }
        Button(onClick = onSave, enabled = canSave) { Text(stringResource(R.string.settings_mode_save)) }
    }
}

@Composable
private fun ModeDeleteDialog(name: String, active: Boolean, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        text = {
            Text(
                stringResource(
                    if (active) R.string.settings_mode_delete_active else R.string.settings_mode_delete_scheduled,
                    name,
                ),
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) { Text(stringResource(R.string.settings_mode_delete)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.cancel)) }
        },
    )
}

@Preview(widthDp = 360, heightDp = 900)
@Composable
private fun ModeEditorContentPreview() {
    DastLauncherTheme {
        ModeEditorContent(
            draft = LauncherMode(id = "work", name = "Work", wallpaperRef = "wallpaper"),
            onDraftChange = {},
            activeModeId = null,
            nfcAvailable = true,
            onPickFavourites = {},
            onPickHide = {},
            onChooseWallpaper = {},
            onBindTag = {},
            onSave = {},
            onDelete = {},
        )
    }
}

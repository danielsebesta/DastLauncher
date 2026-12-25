package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsCardGroup

@Composable
internal fun BackupActionsGroup(enabled: Boolean, onEvent: (BackupEvent) -> Unit, canUndoImport: Boolean = false) {
    SettingsCardGroup {
        setting(SearchableSetting.Export) {
            BackupActionRow(
                icon = Icons.Outlined.Upload,
                title = stringResource(R.string.backup_export_title),
                enabled = enabled,
                onClick = { onEvent(BackupEvent.ExportRequested) },
            )
        }
        setting(SearchableSetting.Import) {
            BackupActionRow(
                icon = Icons.Outlined.Download,
                title = stringResource(R.string.backup_import_title),
                summary = stringResource(R.string.backup_import_summary),
                enabled = enabled,
                onClick = { onEvent(BackupEvent.ImportRequested) },
            )
        }
        if (canUndoImport) {
            unindexed {
                BackupActionRow(
                    icon = Icons.AutoMirrored.Outlined.Undo,
                    title = stringResource(R.string.backup_undo_import),
                    enabled = enabled,
                    onClick = { onEvent(BackupEvent.UndoImportRequested) },
                )
            }
        }
        setting(SearchableSetting.ResetAllSettings) {
            BackupActionRow(
                icon = Icons.Outlined.RestartAlt,
                title = stringResource(R.string.backup_reset_title),
                summary = stringResource(R.string.backup_reset_summary),
                enabled = enabled,
                onClick = { onEvent(BackupEvent.ResetRequested) },
                destructive = true,
            )
        }
    }
}

@Composable
private fun BackupActionRow(
    icon: ImageVector,
    title: String,
    enabled: Boolean,
    onClick: () -> Unit,
    summary: String? = null,
    destructive: Boolean = false,
) {
    SettingsNavigationRow(
        title = title,
        summary = summary,
        onClick = onClick,
        enabled = enabled,
        destructive = destructive,
        leadingContent = {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(Sizes.RowIcon))
        },
    )
}

@Preview(widthDp = 360)
@Composable
private fun BackupActionsGroupPreview() {
    DastLauncherTheme {
        BackupActionsGroup(enabled = true, onEvent = {}, canUndoImport = true)
    }
}

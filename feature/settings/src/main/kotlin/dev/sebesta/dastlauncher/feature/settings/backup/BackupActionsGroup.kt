package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.search.SearchableSetting
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsCardGroup

/** Export, import and reset rows in the same grouped card style as the settings root. */
@Composable
internal fun BackupActionsGroup(enabled: Boolean, onEvent: (BackupEvent) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    SettingsCardGroup {
        setting(SearchableSetting.Export) {
            BackupActionRow(
                symbol = "upload",
                title = stringResource(R.string.backup_export_title),
                summary = stringResource(R.string.backup_export_summary),
                containerColor = scheme.primaryContainer,
                contentColor = scheme.onPrimaryContainer,
                enabled = enabled,
                onClick = { onEvent(BackupEvent.ExportRequested) },
            )
        }
        setting(SearchableSetting.Import) {
            BackupActionRow(
                symbol = "download",
                title = stringResource(R.string.backup_import_title),
                summary = stringResource(R.string.backup_import_summary),
                containerColor = scheme.secondaryContainer,
                contentColor = scheme.onSecondaryContainer,
                enabled = enabled,
                onClick = { onEvent(BackupEvent.ImportRequested) },
            )
        }
        setting(SearchableSetting.ResetAllSettings) {
            BackupActionRow(
                symbol = "restart_alt",
                title = stringResource(R.string.backup_reset_title),
                summary = stringResource(R.string.backup_reset_summary),
                containerColor = scheme.errorContainer,
                contentColor = scheme.onErrorContainer,
                enabled = enabled,
                onClick = { onEvent(BackupEvent.ResetRequested) },
            )
        }
    }
}

@Composable
private fun BackupActionRow(
    symbol: String,
    title: String,
    summary: String,
    containerColor: Color,
    contentColor: Color,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    ListItem(
        onClick = onClick,
        modifier = Modifier.semantics { role = Role.Button },
        enabled = enabled,
        leadingContent = {
            BackupSymbolIcon(
                symbol = symbol,
                containerColor = containerColor,
                contentColor = contentColor,
            )
        },
        supportingContent = { Text(text = summary) },
        verticalAlignment = Alignment.CenterVertically,
        colors = ListItemDefaults.colors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
        ),
    ) {
        Text(text = title)
    }
}

@Preview(widthDp = 360)
@Composable
private fun BackupActionsGroupPreview() {
    DastLauncherTheme {
        BackupActionsGroup(enabled = true, onEvent = {})
    }
}

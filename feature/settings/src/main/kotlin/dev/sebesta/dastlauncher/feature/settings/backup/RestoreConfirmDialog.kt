package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.feature.settings.R

@Composable
internal fun RestoreConfirmDialog(
    summary: RestoreSummary,
    onToggle: (BackupSection) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(text = stringResource(R.string.backup_confirm_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = stringResource(
                        R.string.backup_confirm_written,
                        writtenOnText(summary.writtenOn, LocalLocale.current.platformLocale),
                        summary.appVersion,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                )
                ThemeLines(summary)
                Text(
                    text = stringResource(R.string.backup_confirm_dim, summary.dimPercent),
                    style = MaterialTheme.typography.bodyMedium,
                )
                summary.warnings.forEach { note -> Text(text = noteText(note)) }
                Text(
                    text = stringResource(R.string.backup_confirm_sections),
                    modifier = Modifier.padding(top = Spacing.Medium),
                    style = MaterialTheme.typography.titleSmall,
                )
                val lastTicked = summary.selectedSections.singleOrNull()
                summary.sections.forEach { section ->
                    RestoreSectionRow(
                        section = section,
                        onToggle = onToggle,
                        enabled = section.section != lastTicked,
                    )
                }
                if (summary.invalidSections.isNotEmpty()) {
                    Text(text = invalidSectionsText(summary.invalidSections))
                }
                missingText(summary)?.let { line -> Text(text = line) }
                if (summary.skippedCount > 0) {
                    Text(
                        text = pluralStringResource(
                            R.plurals.backup_confirm_skipped,
                            summary.skippedCount,
                            summary.skippedCount,
                        ),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = summary.canRestore) {
                Text(text = stringResource(R.string.backup_confirm_replace))
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) { Text(text = stringResource(R.string.backup_confirm_cancel)) }
        },
    )
}

@Composable
private fun ThemeLines(summary: RestoreSummary) {
    val lines = listOfNotNull(
        stringResource(R.string.backup_confirm_theme, stringResource(summary.theme.label)),
        stringResource(R.string.settings_pitch_black_title).takeIf { summary.pureBlack },
    )
    lines.forEach { line -> Text(text = line, style = MaterialTheme.typography.bodyMedium) }
}

@Composable
internal fun RestoreSectionRow(
    section: RestoreSection,
    onToggle: (BackupSection) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(
                value = section.isSelected,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = { onToggle(section.section) },
            )
            .heightIn(min = Sizes.MinTouchTarget)
            .padding(vertical = Spacing.ExtraSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        Checkbox(checked = section.isSelected, onCheckedChange = null, enabled = enabled)
        Text(
            text = stringResource(section.section.title()),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(
            text = changesText(section.changedCount),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
@ReadOnlyComposable
private fun invalidSectionsText(invalid: List<BackupSection>): String {
    val titles = invalid.map { stringResource(it.title()) }
    return stringResource(R.string.backup_confirm_invalid, titles.joinToString())
}

@Composable
@ReadOnlyComposable
private fun missingText(summary: RestoreSummary): String? {
    val lines = buildList {
        if (summary.missing.missingApps > 0) {
            add(
                pluralStringResource(
                    R.plurals.backup_missing_apps,
                    summary.missing.missingApps,
                    summary.missing.missingApps,
                ),
            )
        }
        if (summary.missing.missingIconPacks > 0) {
            add(
                pluralStringResource(
                    R.plurals.backup_missing_icon_packs,
                    summary.missing.missingIconPacks,
                    summary.missing.missingIconPacks,
                ),
            )
        }
        if (summary.missing.missingWorkProfiles > 0) {
            add(
                pluralStringResource(
                    R.plurals.backup_missing_work_profiles,
                    summary.missing.missingWorkProfiles,
                    summary.missing.missingWorkProfiles,
                ),
            )
        }
        if (summary.missing.missingShortcuts > 0) {
            add(
                pluralStringResource(
                    R.plurals.backup_missing_shortcuts,
                    summary.missing.missingShortcuts,
                    summary.missing.missingShortcuts,
                ),
            )
        }
        if (summary.missing.modeEntriesKeptForMissingApps > 0) {
            add(
                pluralStringResource(
                    R.plurals.backup_mode_entries_kept,
                    summary.missing.modeEntriesKeptForMissingApps,
                    summary.missing.modeEntriesKeptForMissingApps,
                ),
            )
        }
    }
    return lines.takeIf { it.isNotEmpty() }?.joinToString("\n")
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun RestoreConfirmDialogPreview() {
    DastLauncherTheme {
        RestoreConfirmDialog(
            summary = BackupPreviewData.summary,
            onToggle = {},
            onConfirm = {},
            onCancel = {},
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun RestoreSectionRowPreview() {
    DastLauncherTheme {
        RestoreSectionRow(
            section = RestoreSection(BackupSection.FAVOURITES_AND_FOLDERS, changedCount = 4, isSelected = true),
            onToggle = {},
        )
    }
}

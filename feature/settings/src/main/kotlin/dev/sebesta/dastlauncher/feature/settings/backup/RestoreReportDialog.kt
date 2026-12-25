package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.SkippedItem
import dev.sebesta.dastlauncher.feature.settings.R

@Composable
internal fun RestoreReportDialog(report: RestoreReport, onClose: () -> Unit, onUndo: (() -> Unit)? = null) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(text = stringResource(R.string.backup_report_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (report.wroteNothing) {
                    Text(
                        text = stringResource(R.string.backup_report_nothing),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                report.changed.forEach { section ->
                    Text(text = changedLine(section), modifier = Modifier, style = MaterialTheme.typography.bodyMedium)
                }
                report.skipped.forEach { item ->
                    Text(text = skippedLine(item), style = MaterialTheme.typography.bodyMedium)
                }
                report.repairs.forEach { note -> Text(text = noteText(note)) }
                if (report.invalidSections.isNotEmpty()) {
                    Text(text = invalidSectionsLine(report.invalidSections))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) { Text(text = stringResource(R.string.backup_report_close)) }
        },
        dismissButton = onUndo?.let { undo ->
            { TextButton(onClick = undo) { Text(text = stringResource(R.string.backup_reset_undo)) } }
        },
    )
}

@Composable
@ReadOnlyComposable
private fun changedLine(section: RestoreSection): String = stringResource(
    R.string.backup_report_section_line,
    stringResource(section.section.title()),
    changesText(section.changedCount),
)

@Composable
@ReadOnlyComposable
private fun skippedLine(item: SkippedItem): String = stringResource(
    R.string.backup_report_skipped_line,
    item.packageName,
    skipReasonText(item.reason),
)

@Composable
@ReadOnlyComposable
private fun invalidSectionsLine(invalid: List<BackupSection>): String {
    val titles = invalid.map { stringResource(it.title()) }
    return stringResource(R.string.backup_report_invalid, titles.joinToString())
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun RestoreReportDialogPreview() {
    DastLauncherTheme { RestoreReportDialog(report = BackupPreviewData.report, onClose = {}, onUndo = {}) }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun RestoreReportDialogEmptyPreview() {
    DastLauncherTheme { RestoreReportDialog(report = BackupPreviewData.emptyReport, onClose = {}) }
}

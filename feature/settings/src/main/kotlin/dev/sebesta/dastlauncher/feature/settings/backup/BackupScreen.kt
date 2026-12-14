package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.SettingsNavigationRow
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.preview.PreviewSettingsConditions
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewTheme

/**
 * The body of the "Backup and reset" page: export and import rows, the note about the file, the line an export
 * reports on, and whichever dialog the step draws over them (settings spec rules 43 and 51-59).
 *
 * The page is a body, not a route: the host draws the page header and answers the two pickers, so nothing here opens
 * a system page by itself.
 */
@Composable
internal fun BackupScreen(
    state: BackupUiState,
    onEvent: (BackupEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Back waits while a file is written or read: the system may end the page under an unfinished write (rule 58).
    BackHandler(enabled = state.isBusy) {}
    // Same opaque surface as [SettingsScreen]; the page body is screenshot-tested without the host wrapper.
    Surface(modifier = modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            LazyColumn(modifier = Modifier.weight(1f)) {
                item(key = "note") { BackupFileNote() }
                item(key = "export") {
                    SettingsNavigationRow(
                        title = stringResource(R.string.backup_export_title),
                        onClick = { onEvent(BackupEvent.ExportRequested) },
                        summary = stringResource(R.string.backup_export_summary),
                        enabled = !state.isBusy,
                    )
                }
                item(key = "import") {
                    SettingsNavigationRow(
                        title = stringResource(R.string.backup_import_title),
                        onClick = { onEvent(BackupEvent.ImportRequested) },
                        summary = stringResource(R.string.backup_import_summary),
                        enabled = !state.isBusy,
                    )
                }
                state.notice?.let { notice ->
                    item(key = "notice") { BackupNoticeLine(notice = notice) }
                }
            }
            state.step.progressLabel()?.let { label ->
                BackupProgressRow(label = stringResource(label))
            }
        }
    }
    when (val step = state.step) {
        is BackupStep.Refused -> BackupRefusalDialog(
            refusal = step.refusal,
            onChooseAnotherFile = { onEvent(BackupEvent.ChooseAnotherFileRequested) },
            onDismiss = { onEvent(BackupEvent.Dismissed) },
        )

        is BackupStep.Confirm -> RestoreConfirmDialog(
            summary = step.summary,
            onToggle = { onEvent(BackupEvent.SectionToggled(it)) },
            onConfirm = { onEvent(BackupEvent.RestoreConfirmed) },
            onCancel = { onEvent(BackupEvent.RestoreCancelled) },
        )

        is BackupStep.Done -> RestoreReportDialog(
            report = step.report,
            onClose = { onEvent(BackupEvent.Dismissed) },
        )

        BackupStep.Idle, BackupStep.Exporting, BackupStep.Reading, BackupStep.Applying -> Unit
    }
}

/** One line saying the file is not encrypted and can be read by anyone who has it (rule 47). */
@Composable
internal fun BackupFileNote(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.backup_note),
        modifier = modifier.padding(horizontal = Spacing.Large, vertical = Spacing.Small),
        style = MaterialTheme.typography.bodyMedium,
    )
}

/** What an export answers with, read aloud once when it appears (rule 43). */
@Composable
internal fun BackupNoticeLine(notice: BackupNotice, modifier: Modifier = Modifier) {
    Text(
        text = noticeText(notice),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Small)
            .semantics { liveRegion = LiveRegionMode.Polite },
        style = MaterialTheme.typography.bodyMedium,
    )
}

/** The linear progress of a file being read or written, named for a reader that cannot see the bar. */
@Composable
internal fun BackupProgressRow(label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        LinearProgressIndicator(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Spacing.Small)
                .semantics { contentDescription = label },
        )
    }
}

@PreviewSettingsConditions
@Composable
private fun BackupScreenPreview() {
    SettingsPreviewTheme {
        BackupScreen(state = BackupPreviewData.idle, onEvent = {})
    }
}

@PreviewSettingsConditions
@Composable
private fun BackupScreenExportedPreview() {
    SettingsPreviewTheme {
        BackupScreen(state = BackupPreviewData.exported, onEvent = {})
    }
}

@PreviewSettingsConditions
@Composable
private fun BackupScreenReadingPreview() {
    SettingsPreviewTheme {
        BackupScreen(state = BackupPreviewData.reading, onEvent = {})
    }
}

@Preview(widthDp = 360)
@Composable
private fun BackupFileNotePreview() {
    DastLauncherTheme { BackupFileNote() }
}

@Preview(widthDp = 360)
@Composable
private fun BackupNoticeLinePreview() {
    DastLauncherTheme { BackupNoticeLine(notice = BackupNotice.Exported("DastLauncher backup 2026-12-13.json")) }
}

@Preview(widthDp = 360)
@Composable
private fun BackupProgressRowPreview() {
    DastLauncherTheme { BackupProgressRow(label = "Writing the file") }
}

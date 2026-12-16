package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.activity.compose.BackHandler
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import dev.sebesta.dastlauncher.core.designsystem.motion.RetainedAnimatedVisibility
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.R
import dev.sebesta.dastlauncher.feature.settings.preview.PreviewSettingsConditions
import dev.sebesta.dastlauncher.feature.settings.preview.SettingsPreviewTheme
import dev.sebesta.dastlauncher.feature.settings.ui.SettingsPageColumn

/**
 * The body of the "Backup and reset" page: export, import and reset rows in the same grouped card style as the
 * settings root, the note about the file, the line an export or reset reports on, and whichever dialog the step
 * draws over them (settings spec rules 41, 43 and 51-59).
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
    // The reset confirmation dismisses on Back instead of leaving the page.
    BackHandler(enabled = state.step == BackupStep.ConfirmReset) { onEvent(BackupEvent.ResetCancelled) }
    BackHandler(enabled = state.isBusy && state.step != BackupStep.ConfirmReset) {}
    // Same opaque surface as [SettingsScreen]; the page body is screenshot-tested without the host wrapper.
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    Surface(modifier = modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            SettingsPageColumn(modifier = Modifier.weight(1f)) {
                BackupFileNote()
                BackupActionsGroup(enabled = !state.isBusy, onEvent = onEvent)
                RetainedAnimatedVisibility(
                    value = state.notice,
                    enter = fadeIn(effects) + expandVertically(spatial),
                    exit = fadeOut(effects) + shrinkVertically(spatial),
                    label = "backup notice",
                ) { notice ->
                    BackupNoticeLine(
                        notice = notice,
                        onUndoReset = if (notice == BackupNotice.SettingsReset) {
                            { onEvent(BackupEvent.UndoResetRequested) }
                        } else {
                            null
                        },
                    )
                }
            }
            RetainedAnimatedVisibility(
                value = state.step.progressLabel(),
                enter = fadeIn(effects) + expandVertically(spatial),
                exit = fadeOut(effects) + shrinkVertically(spatial),
                label = "backup progress",
            ) { label ->
                BackupProgressRow(label = stringResource(label))
            }
        }
    }
    BackupStepDialogs(state = state, onEvent = onEvent)
}

/** The dialog of whichever step the state machine is in, drawn over whatever host shows the page's rows. */
@Composable
internal fun BackupStepDialogs(state: BackupUiState, onEvent: (BackupEvent) -> Unit) {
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

        BackupStep.ExportPassword -> ExportPasswordDialog(
            onConfirm = { onEvent(BackupEvent.ExportPasswordConfirmed(it)) },
            onDismiss = { onEvent(BackupEvent.ExportPasswordCancelled) },
        )

        is BackupStep.ImportPassword -> ImportPasswordDialog(
            failed = step.failed,
            onConfirm = { onEvent(BackupEvent.ImportPasswordConfirmed(it)) },
            onDismiss = { onEvent(BackupEvent.ImportPasswordCancelled) },
        )

        BackupStep.ConfirmReset -> BackupResetDialog(
            onConfirm = { onEvent(BackupEvent.ResetConfirmed) },
            onDismiss = { onEvent(BackupEvent.ResetCancelled) },
        )

        BackupStep.Idle, BackupStep.Exporting, BackupStep.Reading, BackupStep.Applying -> Unit
    }
}

/** One line saying backups are plain text unless an export is protected with a password (rule 47). */
@Composable
internal fun BackupFileNote(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.backup_note),
        modifier = modifier.padding(horizontal = Spacing.Large, vertical = Spacing.Small),
        style = MaterialTheme.typography.bodyMedium,
    )
}

/** What an export or reset answers with, read aloud once when it appears (rule 43 and 41). */
@Composable
internal fun BackupNoticeLine(
    notice: BackupNotice,
    modifier: Modifier = Modifier,
    onUndoReset: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Small)
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Text(text = noticeText(notice), style = MaterialTheme.typography.bodyMedium)
        if (onUndoReset != null) {
            TextButton(onClick = onUndoReset) {
                Text(stringResource(R.string.backup_reset_undo))
            }
        }
    }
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

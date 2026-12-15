package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * The backup page with its view model and the two system pickers (settings spec rules 43 and 51).
 *
 * The save picker is offered the name of the file about to be written, and the open picker only JSON. A phone whose
 * system has no documents UI throws when a picker is launched; that becomes a line on the page instead of a crash, and
 * nothing is read or written.
 *
 * @param viewModel the page's state machine, holding the store seams the host supplies.
 */
@Composable
internal fun BackupRoute(
    viewModel: BackupViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val savePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(BACKUP_MIME_TYPE),
    ) { uri ->
        viewModel.onEvent(uri?.let { BackupEvent.ExportTargetChosen(it) } ?: BackupEvent.ExportCancelled)
    }
    val openPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        viewModel.onEvent(uri?.let { BackupEvent.ImportSourceChosen(it) } ?: BackupEvent.ImportCancelled)
    }

    BackupScreen(
        state = state,
        onEvent = { event ->
            when (event) {
                BackupEvent.ExportRequested -> openPickerOrReport(viewModel) {
                    savePicker.launch(viewModel.suggestedFileName())
                }

                BackupEvent.ImportRequested, BackupEvent.ChooseAnotherFileRequested -> {
                    viewModel.onEvent(event)
                    openPickerOrReport(viewModel) { openPicker.launch(arrayOf(BACKUP_MIME_TYPE)) }
                }

                else -> viewModel.onEvent(event)
            }
        },
        modifier = modifier,
    )
}

/** Launches [open]; a system with no documents UI reports it on the page instead of taking the app down. */
private fun openPickerOrReport(viewModel: BackupViewModel, open: () -> Unit) {
    runCatching(open).onFailure { viewModel.onEvent(BackupEvent.PickerMissing) }
}

/** The one kind of file a backup is, so the open picker filters to it (rule 51). */
internal const val BACKUP_MIME_TYPE: String = "application/json"

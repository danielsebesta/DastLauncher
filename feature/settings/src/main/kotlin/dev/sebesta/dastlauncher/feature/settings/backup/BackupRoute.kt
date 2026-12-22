package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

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
                    openPickerOrReport(viewModel) { openPicker.launch(arrayOf(ANY_FILE)) }
                }

                else -> viewModel.onEvent(event)
            }
        },
        modifier = modifier,
    )
}

private fun openPickerOrReport(viewModel: BackupViewModel, open: () -> Unit) {
    runCatching(open).onFailure { viewModel.onEvent(BackupEvent.PickerMissing) }
}

internal const val BACKUP_MIME_TYPE: String = "application/json"

internal const val ANY_FILE: String = "*/*"

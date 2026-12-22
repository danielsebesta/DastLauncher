package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.core.designsystem.component.DastLoadingIndicator
import dev.sebesta.dastlauncher.feature.settings.backup.ANY_FILE
import dev.sebesta.dastlauncher.feature.settings.backup.BackupEvent
import dev.sebesta.dastlauncher.feature.settings.backup.BackupStep
import dev.sebesta.dastlauncher.feature.settings.backup.BackupStepDialogs
import dev.sebesta.dastlauncher.feature.settings.backup.BackupViewModel
import dev.sebesta.dastlauncher.feature.settings.backup.progressLabel

@Composable
internal fun rememberWizardRestore(
    onRestore: () -> Unit,
    backup: BackupViewModel = hiltViewModel(),
): WizardRestore {
    val state by backup.uiState.collectAsStateWithLifecycle()
    val restored by rememberUpdatedState(onRestore)
    var stopped by rememberSaveable { mutableStateOf(false) }
    val answer = { event: BackupEvent ->
        val report = (state.step as? BackupStep.Done)?.report
        backup.onEvent(event)
        when {
            report != null && !report.wroteNothing -> restored()
            event.endsWithoutWriting -> stopped = true
        }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        answer(uri?.let { BackupEvent.ImportSourceChosen(it) } ?: BackupEvent.ImportCancelled)
    }
    val open = {
        stopped = false
        runCatching { picker.launch(arrayOf(ANY_FILE)) }.onFailure { answer(BackupEvent.PickerMissing) }
        Unit
    }
    state.step.progressLabel()?.let { label ->
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {},
            icon = { DastLoadingIndicator(contentDescription = "") },
            text = { Text(stringResource(label)) },
        )
    }
    BackupStepDialogs(
        state = state,
        onEvent = { event ->
            answer(event)
            if (event == BackupEvent.ChooseAnotherFileRequested) open()
        },
    )
    return WizardRestore(stopped, open)
}

internal val BackupEvent.endsWithoutWriting: Boolean
    get() = this == BackupEvent.ImportCancelled ||
        this == BackupEvent.ImportPasswordCancelled ||
        this == BackupEvent.RestoreCancelled ||
        this == BackupEvent.Dismissed ||
        this == BackupEvent.PickerMissing

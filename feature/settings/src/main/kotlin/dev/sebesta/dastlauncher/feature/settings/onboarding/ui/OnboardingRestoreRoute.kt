package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.sebesta.dastlauncher.feature.settings.backup.BACKUP_MIME_TYPE
import dev.sebesta.dastlauncher.feature.settings.backup.BackupEvent
import dev.sebesta.dastlauncher.feature.settings.backup.BackupStep
import dev.sebesta.dastlauncher.feature.settings.backup.BackupViewModel

@Composable
internal fun OnboardingRestoreRoute(
    state: OnboardingUiState.Welcome,
    onEvent: (OnboardingEvent) -> Unit,
    onOpenHome: () -> Unit,
    modifier: Modifier = Modifier,
    backup: BackupViewModel = hiltViewModel(),
) {
    val backupState by backup.uiState.collectAsStateWithLifecycle()
    val restore = remember(backup, onEvent) {
        OnboardingRestore(
            send = { event -> backup.onEvent(event) },
            onEvent = onEvent,
        )
    }
    val openPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        restore.answered(uri?.let { BackupEvent.ImportSourceChosen(it) } ?: BackupEvent.ImportCancelled)
    }
    val launchPicker: () -> Unit = {
        runCatching { openPicker.launch(arrayOf(BACKUP_MIME_TYPE)) }
            .onFailure { restore.answered(BackupEvent.PickerMissing) }
    }
    val openHome by rememberUpdatedState(onOpenHome)
    LaunchedEffect(backupState.step) {
        val step = backupState.step
        if (step is BackupStep.Done) {
            restore.reached(step)
            openHome()
        }
    }

    WelcomeWithRestore(
        state = state,
        backupState = backupState,
        onEvent = onEvent,
        onRequestRestore = {
            restore.requested()
            launchPicker()
        },
        onBackupEvent = { event ->
            restore.answered(event)
            if (event == BackupEvent.ChooseAnotherFileRequested) launchPicker()
        },
        modifier = modifier,
    )
}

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

/**
 * The welcome screen with the backup page's import flow over it (settings spec rules 51 to 62): the same picker,
 * password, refusal, confirmation and apply steps, with the first run's ending instead of the page's report.
 *
 * @param onEvent the first run's own events; the restore's answers reach it through [OnboardingRestore].
 * @param onOpenHome a written file ends the first run and home shows what it brought back.
 * @param backup the state machine the flow runs, the backup page's own view model.
 */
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
        // A phone with no documents UI says so on the welcome screen instead of taking the app down (rule 51).
        runCatching { openPicker.launch(arrayOf(BACKUP_MIME_TYPE)) }
            .onFailure { restore.answered(BackupEvent.PickerMissing) }
    }
    // Rule 7: a file that was written ends the first run, and home shows the settings it brought back.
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
            // "Choose another file" after a refusal opens the picker again (rule 52).
            if (event == BackupEvent.ChooseAnotherFileRequested) launchPicker()
        },
        modifier = modifier,
    )
}

package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.settings.backup.BackupEvent
import dev.sebesta.dastlauncher.feature.settings.backup.BackupPreviewData
import dev.sebesta.dastlauncher.feature.settings.backup.BackupProgressRow
import dev.sebesta.dastlauncher.feature.settings.backup.BackupStep
import dev.sebesta.dastlauncher.feature.settings.backup.BackupStepDialogs
import dev.sebesta.dastlauncher.feature.settings.backup.BackupUiState
import dev.sebesta.dastlauncher.feature.settings.backup.progressLabel

/**
 * The welcome screen with the backup page's import flow over it (settings spec rules 51 to 62): the same password,
 * refusal, confirmation and report dialogs, drawn over the first run instead of over the Backup and reset page.
 *
 * The screen stays behind them, so a cancelled import leaves the user where they were. The line under the buttons
 * says a file is being read or written while the import works.
 *
 * @param onRequestRestore the button was pressed: the first run waits and the host opens the picker.
 * @param onBackupEvent an answer from a dialog; the host hands it to the backup state machine.
 */
@Composable
internal fun WelcomeWithRestore(
    state: OnboardingUiState.Welcome,
    backupState: BackupUiState,
    onEvent: (OnboardingEvent) -> Unit,
    onRequestRestore: () -> Unit,
    onBackupEvent: (BackupEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        WelcomeScreen(
            state = state,
            onEvent = { event ->
                if (event == OnboardingEvent.RestoreRequested) onRequestRestore() else onEvent(event)
            },
            modifier = Modifier.fillMaxSize(),
        )
        backupState.step.progressLabel()?.let { label ->
            BackupProgressRow(
                label = stringResource(label),
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
    BackupStepDialogs(state = backupState, onEvent = onBackupEvent)
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun WelcomeWithRestoreReadingPreview() {
    DastLauncherTheme {
        WelcomeWithRestore(
            state = OnboardingUiState.Welcome(restoring = true),
            backupState = BackupUiState(step = BackupStep.Reading),
            onEvent = {},
            onRequestRestore = {},
            onBackupEvent = {},
        )
    }
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun WelcomeWithRestoreConfirmPreview() {
    DastLauncherTheme {
        WelcomeWithRestore(
            state = OnboardingUiState.Welcome(restoring = true),
            backupState = BackupPreviewData.confirm,
            onEvent = {},
            onRequestRestore = {},
            onBackupEvent = {},
        )
    }
}

package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.settings.R

@Composable
internal fun LockDisclosureSheet(onContinue: () -> Unit, onDismiss: () -> Unit) {
    ExplanationSheet(onDismiss = onDismiss) {
        ExplanationContent(
            title = stringResource(R.string.settings_gesture_lock_disclosure_title),
            body = stringResource(R.string.settings_gesture_lock_disclosure_body),
            continueLabel = stringResource(R.string.settings_gesture_lock_disclosure_continue),
            notNowLabel = stringResource(R.string.settings_gesture_lock_disclosure_not_now),
            onContinue = onContinue,
            onNotNow = onDismiss,
        )
    }
}

@Preview
@Composable
private fun LockDisclosureSheetPreview() {
    DastLauncherTheme { LockDisclosureSheet(onContinue = {}, onDismiss = {}) }
}

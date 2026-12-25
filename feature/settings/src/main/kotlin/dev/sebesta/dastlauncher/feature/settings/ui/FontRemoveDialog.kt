package dev.sebesta.dastlauncher.feature.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.settings.R

@Composable
internal fun FontRemoveDialog(fontName: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    DestructiveConfirmDialog(
        title = stringResource(R.string.settings_font_remove_title),
        body = stringResource(R.string.settings_font_remove_body, fontName),
        confirmLabel = stringResource(R.string.settings_font_remove_confirm),
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    )
}

@Preview
@Composable
private fun FontRemoveDialogPreview() {
    DastLauncherTheme {
        FontRemoveDialog(fontName = "Inter", onConfirm = {}, onDismiss = {})
    }
}

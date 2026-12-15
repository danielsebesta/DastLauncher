package dev.sebesta.dastlauncher.feature.settings.backup

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.settings.R

/**
 * The password step of an import: the file's encryption header was recognised, so this asks for the password
 * before anything is parsed. A wrong one keeps the dialog with its error; [failed] is what the last attempt
 * answered. The confirmed password leaves as a [CharArray] the view model wipes after the decrypt.
 */
@Composable
internal fun ImportPasswordDialog(failed: Boolean, onConfirm: (CharArray) -> Unit, onDismiss: () -> Unit) {
    var password by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.backup_password_import_title)) },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.backup_password_import_body),
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = Spacing.Medium),
                    label = { Text(stringResource(R.string.backup_password_field)) },
                    visualTransformation = PasswordVisualTransformation(),
                    isError = failed,
                    supportingText = if (failed) {
                        { Text(stringResource(R.string.backup_password_wrong)) }
                    } else {
                        null
                    },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(password.toCharArray()) }) {
                Text(stringResource(R.string.backup_password_import_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.backup_reset_cancel)) }
        },
    )
}

@Preview(widthDp = 360)
@Composable
private fun ImportPasswordDialogPreview() {
    DastLauncherTheme { ImportPasswordDialog(failed = false, onConfirm = {}, onDismiss = {}) }
}

@Preview(widthDp = 360)
@Composable
private fun ImportPasswordDialogFailedPreview() {
    DastLauncherTheme { ImportPasswordDialog(failed = true, onConfirm = {}, onDismiss = {}) }
}

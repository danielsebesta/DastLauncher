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
 * The optional password step of an export (settings spec section 9): two fields that must match, or both empty
 * for a plain file. The confirmed password leaves as a [CharArray] the view model wipes after the write; it is
 * never kept in this state or logged.
 */
@Composable
internal fun ExportPasswordDialog(onConfirm: (CharArray?) -> Unit, onDismiss: () -> Unit) {
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    val filled = password.isNotEmpty() || confirmation.isNotEmpty()
    val matches = password == confirmation
    val longEnough = password.length >= MIN_PASSWORD_LENGTH
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.backup_password_export_title)) },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.backup_password_export_body),
                    style = MaterialTheme.typography.bodyMedium,
                )
                PasswordField(
                    value = password,
                    onValueChange = { password = it },
                    label = stringResource(R.string.backup_password_field),
                    modifier = Modifier.padding(top = Spacing.Medium),
                    isError = filled && !longEnough,
                    errorText = if (filled && !longEnough) {
                        stringResource(R.string.backup_password_too_short, MIN_PASSWORD_LENGTH)
                    } else {
                        null
                    },
                )
                PasswordField(
                    value = confirmation,
                    onValueChange = { confirmation = it },
                    label = stringResource(R.string.backup_password_confirm_field),
                    isError = filled && !matches,
                    errorText = if (filled && !matches) {
                        stringResource(R.string.backup_password_mismatch)
                    } else {
                        null
                    },
                    modifier = Modifier.padding(top = Spacing.Small),
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !filled || (matches && longEnough),
                onClick = {
                    onConfirm(if (filled) password.toCharArray() else null)
                },
            ) {
                Text(stringResource(R.string.backup_password_export_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.backup_reset_cancel)) }
        },
    )
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorText: String? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        visualTransformation = PasswordVisualTransformation(),
        isError = isError,
        supportingText = if (errorText != null) {
            { Text(errorText) }
        } else {
            null
        },
        singleLine = true,
    )
}

private const val MIN_PASSWORD_LENGTH: Int = 8

@Preview(widthDp = 360)
@Composable
private fun ExportPasswordDialogPreview() {
    DastLauncherTheme { ExportPasswordDialog(onConfirm = {}, onDismiss = {}) }
}

package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics
import dev.sebesta.dastlauncher.feature.apppopup.logic.commitFolderName

@Composable
internal fun NewFolderPage(
    onCreate: (String) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val prefill = stringResource(R.string.apppopup_folder_name_prefill)
    var field by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(prefill, TextRange(0, prefill.length)))
    }
    val name = commitFolderName(field.text)
    Column(modifier.fillMaxWidth()) {
        SheetHeader(
            header = HeaderModel(title = stringResource(R.string.apppopup_new_folder)),
            onClose = onCancel,
            takeFocus = false,
        )
        NameField(
            value = field,
            onValueChange = { field = it },
            placeholder = prefill,
            maxLength = PopupMetrics.MAX_FOLDER_NAME_LENGTH,
            onDone = { name?.let(onCreate) },
            modifier = Modifier.padding(horizontal = Spacing.Large, vertical = Spacing.Small),
        )
        Button(
            onClick = { name?.let(onCreate) },
            enabled = name != null,
            modifier = Modifier
                .fillMaxWidth()
                .padding(Spacing.Large),
        ) {
            Text(text = stringResource(R.string.apppopup_create))
        }
    }
}

@Preview
@Composable
private fun NewFolderPagePreview() {
    DastLauncherTheme {
        NewFolderPage(onCreate = {}, onCancel = {})
    }
}

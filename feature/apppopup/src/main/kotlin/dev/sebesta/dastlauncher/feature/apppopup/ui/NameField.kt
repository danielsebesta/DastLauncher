package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics

@Composable
internal fun NameField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    placeholder: String,
    maxLength: Int,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    OutlinedTextField(
        value = value,
        onValueChange = { next -> onValueChange(next.capped(maxLength)) },
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(focus),
        label = { Text(text = stringResource(R.string.apppopup_name)) },
        placeholder = { Text(text = placeholder) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
    )
}

private fun TextFieldValue.capped(maxLength: Int): TextFieldValue {
    if (text.length <= maxLength) return this
    return copy(text = text.take(maxLength), selection = TextRange(maxLength.coerceAtMost(selection.end)))
}

@Preview
@Composable
private fun NameFieldPreview() {
    DastLauncherTheme {
        NameField(
            value = TextFieldValue("Maps", TextRange(0, "Maps".length)),
            onValueChange = {},
            placeholder = "Maps",
            maxLength = PopupMetrics.MAX_NAME_LENGTH,
            onDone = {},
        )
    }
}

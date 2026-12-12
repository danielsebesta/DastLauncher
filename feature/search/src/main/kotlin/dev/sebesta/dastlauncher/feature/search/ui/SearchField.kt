package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

/**
 * The search field. Back and clear are buttons, and Esc clears the text and then closes (section 5). The keyboard is
 * asked for no auto-correction and no auto-capitalisation (rule 41); its action key and Enter open the best match.
 */
@Composable
internal fun SearchField(
    fieldState: TextFieldState,
    onEnter: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = stringResource(R.string.search_field_label)
    TextField(
        state = fieldState,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Small)
            .semantics { contentDescription = label }
            .onPreviewKeyEvent { event -> event.escapes(fieldState, onClose) },
        lineLimits = TextFieldLineLimits.SingleLine,
        placeholder = { Text(text = label) },
        leadingIcon = {
            IconButton(onClick = onClose) {
                Icon(painterResource(R.drawable.search_ic_back), stringResource(R.string.search_action_close))
            }
        },
        trailingIcon = if (fieldState.text.isNotEmpty()) {
            {
                IconButton(onClick = { fieldState.clearText() }) {
                    Icon(painterResource(R.drawable.search_ic_clear), stringResource(R.string.search_action_clear))
                }
            }
        } else {
            null
        },
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.None,
            autoCorrectEnabled = false,
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Search,
        ),
        onKeyboardAction = { onEnter() },
        shape = MaterialTheme.shapes.extraLarge,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
    )
}

private fun KeyEvent.escapes(fieldState: TextFieldState, onClose: () -> Unit): Boolean {
    if (key != Key.Escape) return false
    if (type == KeyEventType.KeyUp) {
        if (fieldState.text.isEmpty()) onClose() else fieldState.clearText()
    }
    return true
}

@Preview(widthDp = 360)
@Composable
private fun SearchFieldPreview() {
    SearchPreviewTheme { SearchField(rememberTextFieldState("maps"), onEnter = {}, onClose = {}) }
}

@Preview(widthDp = 360)
@Composable
private fun EmptySearchFieldPreview() {
    SearchPreviewTheme { SearchField(rememberTextFieldState(), onEnter = {}, onClose = {}) }
}

package dev.sebesta.dastlauncher.feature.search.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarState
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.search.R
import dev.sebesta.dastlauncher.feature.search.SearchEvent
import dev.sebesta.dastlauncher.feature.search.SearchMenuState
import dev.sebesta.dastlauncher.feature.search.preview.SearchPreviewTheme

/**
 * The search field: a Material 3 search bar input on its search bar container (F-17, WP-9).
 *
 * The search screen itself is the expanded search surface, so the bar state starts expanded and the container is a
 * plain [Surface] in the search bar container role from `color.md` (`surfaceContainerHigh`) with the search bar
 * input shape. Back and clear are buttons, and Esc clears the text and then closes (section 5). The keyboard is
 * asked for no auto-correction and no auto-capitalisation (rule 41); its action key and Enter open the best match.
 *
 * There is deliberately no `contentDescription` override on the field: the placeholder ("Search") is the empty
 * hint and the typed query stays exposed through the editable text semantics for TalkBack.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SearchField(
    fieldState: TextFieldState,
    onEnter: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    menu: SearchMenuState = SearchMenuState(),
    onMenuEvent: (SearchEvent) -> Unit = {},
) {
    val label = stringResource(R.string.search_field_label)
    val searchBarState = rememberSearchBarState(SearchBarValue.Expanded)
    val searchBarColors = SearchBarDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.Large, vertical = Spacing.Small),
        shape = SearchBarDefaults.inputFieldShape,
        color = searchBarColors.containerColor,
    ) {
        SearchBarDefaults.InputField(
            textFieldState = fieldState,
            searchBarState = searchBarState,
            onSearch = { onEnter() },
            modifier = Modifier
                .fillMaxWidth()
                .onPreviewKeyEvent { event -> event.escapes(fieldState, onClose) },
            placeholder = { Text(text = label) },
            leadingIcon = {
                IconButton(onClick = onClose) {
                    Icon(painterResource(R.drawable.search_ic_back), stringResource(R.string.search_action_close))
                }
            },
            trailingIcon = {
                Row {
                    SearchOptionsMenu(menu = menu, onEvent = onMenuEvent)
                    val clearEffects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
                    AnimatedVisibility(
                        visible = fieldState.text.isNotEmpty(),
                        enter = fadeIn(clearEffects),
                        exit = fadeOut(clearEffects),
                        label = "search clear button",
                    ) {
                        IconButton(onClick = { fieldState.clearText() }) {
                            Icon(
                                painterResource(R.drawable.search_ic_clear),
                                stringResource(R.string.search_action_clear),
                            )
                        }
                    }
                }
            },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Search,
            ),
            lineLimits = TextFieldLineLimits.SingleLine,
            shape = SearchBarDefaults.inputFieldShape,
            colors = SearchBarDefaults.inputFieldColors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
            ),
        )
    }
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

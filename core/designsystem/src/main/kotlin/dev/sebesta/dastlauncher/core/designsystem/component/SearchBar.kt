package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.animation.core.snap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExpandedFullScreenSearchBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

// The state-based SearchBar, ExpandedFullScreenSearchBar and SearchBarDefaults.InputField are stable in
// Material 3 1.5.0; the older query/active overloads are deprecated there and are not used. This file needs no
// experimental opt-in. The wrapper exists for the house rules below, not to hide an annotation.

/**
 * The contained search bar for a page that searches a list of its own (settings, a picker): a filled pill that
 * expands to a full-screen results page when tapped, and collapses back with the same query in place. The
 * home-screen search overlay is its own thing and does not use this.
 *
 * The query lives in the caller's [textFieldState], so filtering, clearing and restoring it stay with the page;
 * [onSearch] fires on the keyboard's search action with the submitted text. [content] is the results list,
 * shown only while expanded. The input field wears [FilledSearchFieldDefaults], the same pill as a search field
 * that filters in place, so the two never look like different controls.
 *
 * TalkBack lands on the field by its [placeholder], which is therefore the field's name ("Search settings"),
 * not a hint that repeats the page title. [leadingIcon] is decorative; a [trailingIcon] that acts (clear,
 * voice) must carry its own content description and be a real button. Expansion and collapse ride the theme's
 * spatial spring and snap under reduced motion. At a 200 % font scale the field grows with its text and the
 * results page scrolls as a list; start and end mirror in RTL, including the back affordance Material draws
 * while expanded.
 */
@Composable
fun DastSearchBar(
    textFieldState: TextFieldState,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onSearch: (String) -> Unit = {},
    leadingIcon: @Composable () -> Unit = {},
    trailingIcon: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val expandSpec = if (DastTheme.reducedMotion) {
        snap<Float>()
    } else {
        MaterialTheme.motionScheme.defaultSpatialSpec()
    }
    val state = rememberSearchBarState(
        initialValue = SearchBarValue.Collapsed,
        animationSpecForExpand = expandSpec,
        animationSpecForCollapse = expandSpec,
    )
    val inputField: @Composable () -> Unit = {
        SearchBarDefaults.InputField(
            textFieldState = textFieldState,
            searchBarState = state,
            onSearch = onSearch,
            enabled = enabled,
            placeholder = { Text(text = placeholder) },
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            colors = FilledSearchFieldDefaults.colors(),
        )
    }
    // One emitter for the pair: the collapsed pill in place, and the expanded page it opens.
    Box(modifier) {
        SearchBar(
            state = state,
            inputField = inputField,
            modifier = Modifier.fillMaxWidth(),
            shape = FilledSearchFieldDefaults.shape,
        )
        ExpandedFullScreenSearchBar(
            state = state,
            inputField = inputField,
            modifier = Modifier.fillMaxWidth(),
            content = content,
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun DastSearchBarPreview() {
    DastLauncherTheme {
        DastSearchBar(
            textFieldState = rememberTextFieldState(),
            placeholder = "Search settings",
            leadingIcon = {
                Icon(
                    painter = painterResource(R.drawable.designsystem_ic_work),
                    contentDescription = null,
                )
            },
            trailingIcon = {
                IconButton(onClick = {}) {
                    Icon(
                        painter = painterResource(R.drawable.designsystem_ic_arrow_back),
                        contentDescription = "Clear search",
                    )
                }
            },
        ) {
            Text(text = "Results")
        }
    }
}

@Preview(widthDp = 360, fontScale = 2f, locale = "ar")
@Composable
private fun DastSearchBarLargeFontRtlPreview() {
    DastLauncherTheme {
        DastSearchBar(
            textFieldState = rememberTextFieldState(),
            placeholder = "Search settings",
        ) {
            Text(text = "Results")
        }
    }
}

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

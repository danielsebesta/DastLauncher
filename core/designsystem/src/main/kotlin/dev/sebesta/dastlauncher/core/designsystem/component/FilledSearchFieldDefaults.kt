package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

/**
 * The one look of a search field that filters a list in place (settings, the widget picker, the favourite picker):
 * a filled pill on `surfaceContainerHigh` without an indicator line, like the search screen's input. Callers pass
 * these to a Material [TextField] and add the leading search icon.
 */
object FilledSearchFieldDefaults {
    /** The pill: Material's `extraLarge` step, the search bar's own corner. */
    val shape: Shape
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.shapes.extraLarge

    /** `surfaceContainerHigh` in every state, no indicator line. */
    @Composable
    fun colors(): TextFieldColors {
        val container = MaterialTheme.colorScheme.surfaceContainerHigh
        return TextFieldDefaults.colors(
            focusedContainerColor = container,
            unfocusedContainerColor = container,
            disabledContainerColor = container,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
        )
    }
}

@Preview(widthDp = 360)
@Composable
private fun FilledSearchFieldPreview() {
    DastLauncherTheme {
        TextField(
            value = "",
            onValueChange = {},
            modifier = Modifier.fillMaxWidth().padding(Spacing.Large),
            placeholder = { Text("Search") },
            singleLine = true,
            shape = FilledSearchFieldDefaults.shape,
            colors = FilledSearchFieldDefaults.colors(),
        )
    }
}

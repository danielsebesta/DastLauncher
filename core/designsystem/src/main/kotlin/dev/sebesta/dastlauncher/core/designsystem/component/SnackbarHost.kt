package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

@Composable
fun DastSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val actionOnNewLine = LocalDensity.current.fontScale >= LARGE_FONT_SCALE
    SnackbarHost(hostState = hostState, modifier = modifier) { data ->
        Snackbar(
            snackbarData = data,
            modifier = Modifier
                .padding(horizontal = Spacing.Large, vertical = Spacing.Large)
                .widthIn(max = MAX_WIDTH),
            actionOnNewLine = actionOnNewLine,
            shape = MaterialTheme.shapes.large,
        )
    }
}

private const val LARGE_FONT_SCALE = 1.3f
private val MAX_WIDTH = 560.dp

@Preview(widthDp = 360)
@Composable
private fun DastSnackbarHostPreview() {
    DastLauncherTheme {
        DastSnackbarHost(hostState = remember { SnackbarHostState() })
    }
}

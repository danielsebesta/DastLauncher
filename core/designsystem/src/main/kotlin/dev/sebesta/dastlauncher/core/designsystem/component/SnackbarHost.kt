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

// SnackbarHost and Snackbar are stable in Material 3 1.5.0, so this file needs no experimental opt-in. The
// wrapper exists for the house rules below, not to hide an annotation.

/**
 * Where transient messages land ("App hidden", with Undo): one host per page, placed by the caller where the
 * thumb and the eye already are, fed through the caller's [hostState] so showing, queueing and timing stay
 * with the page. A message that must not be missed does not belong here; use
 * [dev.sebesta.dastlauncher.core.designsystem.component.InlineBanner], which waits to be read.
 *
 * Material announces the message politely to TalkBack and keeps the action reachable after it; keep the action
 * label a verb ("Undo") rather than repeating the message. At a 200 % font scale the action drops onto its own
 * line instead of squeezing the message into a column, and the bar stops growing at a readable width on a wide
 * window. It sits clear of the window edges by [Spacing.Large] on both sides, so RTL needs no caller work, and
 * its arrival and dismissal ride the theme's motion scheme, a snap under reduced motion.
 */
@Composable
fun DastSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val actionOnNewLine = LocalDensity.current.fontScale >= LARGE_FONT_SCALE
    SnackbarHost(
        hostState = hostState,
        modifier = modifier
            .padding(horizontal = Spacing.Large, vertical = Spacing.Large)
            .widthIn(max = MAX_WIDTH),
    ) { data ->
        Snackbar(
            snackbarData = data,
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

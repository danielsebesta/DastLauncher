package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun rememberDastTopAppBarScroll(): DastTopAppBarScroll {
    val behavior = TopAppBarDefaults.pinnedScrollBehavior()
    return remember(behavior) { DastTopAppBarScroll(behavior) }
}

/**
 * A page's title bar: Material's small top app bar with the title as a heading and, when [onBack] is set, the back
 * button leading. It takes the top inset itself, so its scrolled colour reaches under the status bar; the page
 * around it keeps clear of the other sides only.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DastTopAppBar(
    title: String,
    scroll: DastTopAppBarScroll,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    TopAppBar(
        title = { Text(text = title, modifier = Modifier.semantics { heading() }) },
        modifier = modifier,
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(R.drawable.designsystem_ic_arrow_back),
                        contentDescription = stringResource(R.string.designsystem_action_back),
                    )
                }
            }
        },
        windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top),
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        scrollBehavior = scroll.behavior,
    )
}

@Preview(widthDp = 360)
@Composable
private fun DastTopAppBarPreview() {
    DastLauncherTheme {
        DastTopAppBar(title = "Appearance", scroll = rememberDastTopAppBarScroll(), onBack = {})
    }
}

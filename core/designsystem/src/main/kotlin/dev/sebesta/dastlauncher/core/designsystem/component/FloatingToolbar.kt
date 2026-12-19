package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.FloatingToolbarExitDirection
import androidx.compose.material3.FloatingToolbarScrollBehavior
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme

@Composable
fun DastFloatingToolbar(
    expanded: Boolean,
    contentDescription: String,
    modifier: Modifier = Modifier,
    scrollBehavior: FloatingToolbarScrollBehavior? = null,
    leadingContent: @Composable RowScope.() -> Unit = {},
    trailingContent: @Composable RowScope.() -> Unit = {},
    content: @Composable RowScope.() -> Unit,
) {
    HorizontalFloatingToolbar(
        expanded = expanded,
        modifier = modifier.semantics {
            this.contentDescription = contentDescription
            isTraversalGroup = true
        },
        colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
            toolbarContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            toolbarContentColor = MaterialTheme.colorScheme.onSurface,
        ),
        scrollBehavior = scrollBehavior,
        leadingContent = leadingContent,
        trailingContent = trailingContent,
        content = content,
    )
}

@Composable
fun rememberDastFloatingToolbarScrollBehavior(): FloatingToolbarScrollBehavior? {
    if (DastTheme.reducedMotion) return null
    return FloatingToolbarDefaults.exitAlwaysScrollBehavior(
        exitDirection = FloatingToolbarExitDirection.Bottom,
        snapAnimationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
    )
}

@Preview(widthDp = 360)
@Composable
private fun DastFloatingToolbarPreview() {
    DastLauncherTheme {
        DastFloatingToolbar(
            expanded = true,
            contentDescription = "App actions",
            leadingContent = {
                IconButton(onClick = {}) {
                    Icon(
                        painter = painterResource(R.drawable.designsystem_ic_arrow_back),
                        contentDescription = "Back",
                    )
                }
            },
        ) {
            IconButton(onClick = {}) {
                Icon(
                    painter = painterResource(R.drawable.designsystem_ic_work),
                    contentDescription = "Work profile",
                )
            }
            Text(text = "3 selected")
        }
    }
}

@Preview(widthDp = 360, fontScale = 2f, locale = "ar")
@Composable
private fun DastFloatingToolbarLargeFontRtlPreview() {
    DastLauncherTheme {
        DastFloatingToolbar(expanded = true, contentDescription = "App actions") {
            IconButton(onClick = {}) {
                Icon(
                    painter = painterResource(R.drawable.designsystem_ic_work),
                    contentDescription = "Work profile",
                )
            }
            Text(text = "3 selected")
        }
    }
}

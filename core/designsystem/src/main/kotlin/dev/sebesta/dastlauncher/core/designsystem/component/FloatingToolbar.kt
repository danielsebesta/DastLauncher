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

// HorizontalFloatingToolbar and its scroll behaviour are stable in Material 3 1.5.0, so this file needs no
// experimental opt-in. The wrapper exists for the house rules below, not to hide an annotation.

/**
 * The floating action bar for a list page: a horizontal pill that hovers over the content near the thumb instead
 * of a top app bar the thumb cannot reach. Only the horizontal form is wrapped; a vertical rail would fight the
 * alphabet rail for the same edge.
 *
 * TalkBack reads the bar as one traversal group named by [contentDescription] (for example "App actions"), then
 * each action inside it, so every action still needs its own label. [leadingContent] and [trailingContent] are
 * the slots that stay visible while the bar is collapsed to [expanded] = false; put the one action that must
 * never disappear there. Start and end follow the layout direction, so the bar mirrors in RTL without caller
 * work. At a 200 % font scale the pill grows with its content rather than clipping it: keep labels out of the
 * bar (icon buttons with descriptions) and let the group name carry the meaning.
 *
 * The container is `surfaceContainerHigh`, one step above the page, so the pill stays legible over both a
 * surface and the wallpaper. Expansion animates on the theme's spatial spring, which is a snap under reduced
 * motion.
 */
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

/**
 * Scroll behaviour that slides a [DastFloatingToolbar] off the bottom edge while the list scrolls down and
 * brings it back on the way up, settling with the theme's spatial spring (never a linear tween).
 *
 * Under reduced motion this returns null: the bar simply stays where it is instead of travelling, and the
 * caller passes the result straight to [DastFloatingToolbar] either way.
 */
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

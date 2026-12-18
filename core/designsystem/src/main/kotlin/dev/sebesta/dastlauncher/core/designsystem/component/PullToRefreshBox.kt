@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package dev.sebesta.dastlauncher.core.designsystem.component

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.R
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.DastTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing

// PullToRefreshBox itself is stable in Material 3 1.5.0, but the expressive LoadingIndicator it is paired with
// here is still experimental; this file is the only place that opts in.

/**
 * Pull-to-refresh for a list that reloads from the device (the app list after an install, notifications): the
 * gesture re-reads local data, it never implies a network fetch in a launcher that works offline.
 *
 * [content] must be scrollable for the gesture to arm, and the same reload must also be reachable without the
 * gesture (a menu item or a button), because TalkBack and switch users cannot pull. While [isRefreshing] the
 * indicator is announced once as a polite live region ("Refreshing") instead of leaving the change silent.
 * Under reduced motion the morphing loading indicator is replaced by a still pill with that same word, which
 * also wraps instead of clipping at a 200 % font scale; otherwise the indicator's motion rides the theme's
 * motion scheme. The indicator is centred, so RTL needs no caller work.
 */
@Composable
fun DastPullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val state = rememberPullToRefreshState()
    val refreshingLabel = stringResource(R.string.designsystem_refreshing)
    val reducedMotion = DastTheme.reducedMotion
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        state = state,
        enabled = enabled,
        indicator = {
            if (reducedMotion) {
                if (isRefreshing) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = Spacing.Large)
                            .semantics {
                                liveRegion = LiveRegionMode.Polite
                                contentDescription = refreshingLabel
                            },
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ) {
                        Text(
                            text = refreshingLabel,
                            modifier = Modifier.padding(
                                horizontal = Spacing.Large,
                                vertical = Spacing.Small,
                            ),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            } else {
                PullToRefreshDefaults.LoadingIndicator(
                    state = state,
                    isRefreshing = isRefreshing,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .semantics {
                            if (isRefreshing) {
                                liveRegion = LiveRegionMode.Polite
                                contentDescription = refreshingLabel
                            }
                        },
                )
            }
        },
        content = content,
    )
}

@Preview(widthDp = 360, heightDp = 320)
@Composable
private fun DastPullToRefreshBoxPreview() {
    DastLauncherTheme {
        DastPullToRefreshBox(isRefreshing = true, onRefresh = {}) {
            LazyColumn {
                item { Text(text = "Apps") }
            }
        }
    }
}

@Preview(widthDp = 360, heightDp = 320, fontScale = 2f, locale = "ar")
@Composable
private fun DastPullToRefreshBoxLargeFontRtlPreview() {
    DastLauncherTheme(reducedMotion = true) {
        DastPullToRefreshBox(isRefreshing = true, onRefresh = {}) {
            LazyColumn {
                item { Text(text = "Apps") }
            }
        }
    }
}

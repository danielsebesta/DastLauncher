package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.dialog
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.motion.ExpressiveMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.RowAnchor
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics

/**
 * The one popup the Row popup and the Folder popup are: a `surfaceContainerHigh` card with 28 dp corners, centred
 * between equal margins and at most 360 dp wide, over the standard scrim that takes every touch.
 *
 * With an [anchor] the card grows out of that row and stays beside it; without one it grows from its own centre and
 * sits in the middle of the window. A tap or a drag outside the card, Back and Escape shrink it back and then call
 * [onClose]; with reduced motion it fades instead. [content] gets the same close request for its header's button.
 * The card is announced as a pane called [title]. Its content scrolls when it is taller than the window allows, and
 * the [footer] stays in view under it, set off by a divider while the content overflows.
 */
internal const val FOOTER_DIVIDER_TAG = "popup-footer-divider"

@Composable
internal fun CenteredPopup(
    title: String,
    environment: SheetEnvironment,
    onClose: () -> Unit,
    onEvent: (AppPopupEvent) -> Unit,
    modifier: Modifier = Modifier,
    anchor: RowAnchor? = null,
    maxHeightFraction: Float = PopupMetrics.MAX_HEIGHT_FRACTION,
    visible: Boolean = true,
    onExit: () -> Unit = {},
    footer: (@Composable () -> Unit)? = null,
    content: @Composable (requestClose: () -> Unit) -> Unit,
) {
    ExpressiveMotion {
        val reveal = rememberPopupReveal(onClose = onClose, visible = visible, onExit = onExit)
        Box(
            modifier
                .fillMaxSize()
                .onPreviewKeyEvent { event ->
                    val escape = event.key == Key.Escape && event.type == KeyEventType.KeyUp
                    if (escape) reveal.close()
                    escape
                },
        ) {
            PopupScrim(alpha = { reveal.progress }, onDismiss = reveal::close)
            PopupLayout(
                anchor = anchor,
                thumbSide = environment.thumbSide,
                fold = environment.fold,
                maxHeightFraction = maxHeightFraction,
                reveal = { reveal.growth },
                alpha = { reveal.opacity },
            ) {
                PopupCard(title = title, footer = footer) { content(reveal::close) }
            }
            PopupNoticeHost(
                notice = environment.notice,
                onEvent = onEvent,
                modifier = Modifier.align(Alignment.BottomCenter).safeDrawingPadding().padding(Spacing.Large),
            )
        }
    }
}

@Composable
private fun PopupCard(
    title: String,
    footer: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(title) { focusRequester.requestFocus() }
    Surface(
        modifier = modifier
            .focusRequester(focusRequester)
            .focusable()
            .semantics {
                dialog()
                paneTitle = title
                isTraversalGroup = true
            },
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        val scroll = rememberScrollState()
        Column {
            Column(Modifier.weight(1f, fill = false).verticalScroll(scroll)) {
                content()
            }
            if (footer != null) {
                if (scroll.canScrollForward ||
                    scroll.canScrollBackward
                ) {
                    HorizontalDivider(Modifier.testTag(FOOTER_DIVIDER_TAG))
                }
                footer()
            }
        }
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun CenteredPopupPreview() {
    DastLauncherTheme {
        CenteredPopup(
            title = "Preview",
            environment = SheetEnvironment(thumbSide = ThumbSide.Right),
            onClose = {},
            onEvent = {},
            anchor = RowAnchor(left = 0, top = 400, right = 1080, bottom = 520),
        ) {
            Text(text = "Preview", modifier = Modifier.padding(Spacing.Large))
        }
    }
}

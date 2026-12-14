package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.PopupNotice
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.RowAnchor
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationAction
import dev.sebesta.dastlauncher.feature.apppopup.RowPopupUiState
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics
import dev.sebesta.dastlauncher.feature.apppopup.logic.RowPopupBlocks
import dev.sebesta.dastlauncher.feature.apppopup.logic.blocks

/**
 * The card's content, top to bottom as rule 55 orders it. Each block is present only when it has something to show.
 * It is announced as a pane with the app's name, and its reading order is its visual order.
 */
@Composable
internal fun RowPopupCard(
    state: RowPopupUiState,
    nowMillis: Long,
    onEvent: (AppPopupEvent) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    widget: (@Composable () -> Unit)? = null,
    loadShortcutIcon: (suspend (shortcutId: String, sizePx: Int) -> ImageBitmap?)? = null,
) {
    val content = state.content
    val blocks = state.blocks(hasWidgetSlot = widget != null)
    val title = stringResource(R.string.apppopup_row_popup_title, content.shownName)
    Surface(
        modifier = modifier.semantics {
            paneTitle = title
            isTraversalGroup = true
        },
        shape = RectangleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = Spacing.Small)) {
            val header = content.toHeader(LocalContext.current.packageName)
            val onActivate = { onEvent(AppPopupEvent.LaunchApp(content.entryId)) }
            if (icon != null) {
                SheetHeader(header = header, onClose = onClose, onActivate = onActivate, icon = icon)
            } else {
                SheetHeader(header = header, onClose = onClose, onActivate = onActivate)
            }
            blocks.stateLine?.let { StateLineRow(line = it, onEvent = onEvent) }
            if (blocks.widget && widget != null) {
                Column(
                    Modifier.fillMaxWidth().heightIn(
                        max =
                        windowSize().height * PopupMetrics.ROW_POPUP_WIDGET_FRACTION,
                    ),
                ) {
                    widget()
                }
            }
            if (blocks.accessPrompt) {
                NotificationAccessPrompt(
                    onAllow = { onEvent(AppPopupEvent.AllowNotificationAccess) },
                    onDismiss = { onEvent(AppPopupEvent.DismissNotificationAccess) },
                    modifier = Modifier.padding(horizontal = Spacing.Large, vertical = Spacing.Small),
                )
            }
            if (blocks.notifications.isNotEmpty()) {
                RowNotificationsBlock(
                    notifications = blocks.notifications,
                    nowMillis = nowMillis,
                    onEvent = onEvent,
                    sendingKeys = state.content.sendingReplyKeys,
                    replyFailed = state.notice is PopupNotice.ReplyFailed,
                )
            } else if (blocks.notificationsEmpty) {
                NotificationsEmptyLine()
            }
            ShortcutsOrNothing(blocks = blocks, onEvent = onEvent, loadShortcutIcon = loadShortcutIcon)
            TextButton(
                onClick = { onEvent(AppPopupEvent.MoreOptions) },
                modifier = Modifier.padding(horizontal = Spacing.Small).heightIn(min = Sizes.MinTouchTarget),
            ) {
                Text(text = stringResource(R.string.apppopup_more_options))
            }
        }
    }
}

/** Access is on and the app has no cards, yet another block still shows: the "No notifications" line (spec §3). */
@Composable
private fun NotificationsEmptyLine() {
    BlockHeading(text = stringResource(R.string.apppopup_heading_notifications))
    Text(
        text = stringResource(R.string.apppopup_no_notifications),
        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.Large, vertical = Spacing.Small),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/** The shortcut block, or the "Nothing to show" line when no block above it had anything either. */
@Composable
private fun ShortcutsOrNothing(
    blocks: RowPopupBlocks,
    onEvent: (AppPopupEvent) -> Unit,
    loadShortcutIcon: (suspend (shortcutId: String, sizePx: Int) -> ImageBitmap?)?,
) {
    Column(Modifier.fillMaxWidth()) {
        ShortcutBlock(section = blocks.shortcuts, onEvent = onEvent, onCreateChoices = {}, loadIcon = loadShortcutIcon)
        if (blocks.isEmpty) {
            Text(
                text = stringResource(R.string.apppopup_nothing_to_show),
                modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.Large, vertical = Spacing.Medium),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview
@Composable
private fun RowPopupCardPreview() {
    DastLauncherTheme {
        RowPopupCard(
            state = samplePopupState(),
            nowMillis = 0,
            onEvent = {},
            onClose = {},
        )
    }
}

internal fun samplePopupState() = RowPopupUiState(
    content = sampleApp(),
    anchor = RowAnchor(0, 0, 1, 1),
    notifications = listOf(
        RowNotification(
            key = "a",
            title = "Alice",
            body = "On my way",
            postedAtMillis = 0,
            actions = listOf(RowNotificationAction("mute", "Mute")),
        ),
    ),
)

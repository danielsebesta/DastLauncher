package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import dev.sebesta.dastlauncher.core.designsystem.motion.RetainedAnimatedVisibility
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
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
 * The card's content, top to bottom as rule 55 orders it. Each block is present only when it has something to show;
 * an app with no notifications has no Notifications heading and no empty line. The card around it and the "More
 * options" footer under it are [RowPopup]'s.
 */
@Composable
internal fun RowPopupContent(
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
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    var notificationsOnly by rememberSaveable { mutableStateOf(false) }
    val only = notificationsOnly && blocks.notifications.isNotEmpty()
    Column(modifier) {
        val header = content.toHeader(LocalContext.current.packageName)
        val onActivate = { onEvent(AppPopupEvent.LaunchApp(content.entryId)) }
        val closeTint = MaterialTheme.colorScheme.onSurfaceVariant
        val headingStyle = MaterialTheme.typography.labelMedium
        SheetHeader(
            header = header,
            onClose = onClose,
            onActivate = onActivate,
            closeTint = closeTint,
            icon = icon ?: { LetterIcon(label = header.title, profile = header.profile) },
        )
        StateLineAndWidget(blocks = blocks, widget = widget.takeUnless { only }, onEvent = onEvent)
        RowPopupAccessPrompt(visible = blocks.accessPrompt, onEvent = onEvent)
        RetainedAnimatedVisibility(
            value = blocks.notifications.takeIf { it.isNotEmpty() },
            enter = fadeIn(effects) + expandVertically(spatial),
            exit = fadeOut(effects) + shrinkVertically(spatial),
            label = "row popup notifications",
        ) { notifications ->
            RowNotificationsBlock(
                notifications = notifications,
                nowMillis = nowMillis,
                onEvent = onEvent,
                sendingKeys = state.content.sendingReplyKeys,
                replyFailed = state.notice is PopupNotice.ReplyFailed,
                headingStyle = headingStyle,
                notificationsOnly = only,
                onToggleNotificationsOnly = { notificationsOnly = !notificationsOnly },
            )
        }
        if (!only) {
            ShortcutsOrNothing(
                blocks = blocks,
                onEvent = onEvent,
                headingStyle = headingStyle,
                loadShortcutIcon = loadShortcutIcon,
            )
        }
    }
}

@Composable
private fun StateLineAndWidget(
    blocks: RowPopupBlocks,
    widget: (@Composable () -> Unit)?,
    onEvent: (AppPopupEvent) -> Unit,
) {
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    RetainedAnimatedVisibility(
        value = blocks.stateLine,
        enter = fadeIn(effects) + expandVertically(spatial),
        exit = fadeOut(effects) + shrinkVertically(spatial),
        label = "row popup state line",
    ) { stateLine ->
        StateLineRow(line = stateLine, onEvent = onEvent)
    }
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
}

@Composable
private fun RowPopupAccessPrompt(
    visible: Boolean,
    onEvent: (AppPopupEvent) -> Unit,
) {
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(effects) + expandVertically(spatial),
        exit = fadeOut(effects) + shrinkVertically(spatial),
        label = "row popup access prompt",
    ) {
        NotificationAccessPrompt(
            onAllow = { onEvent(AppPopupEvent.AllowNotificationAccess) },
            onDismiss = { onEvent(AppPopupEvent.DismissNotificationAccess) },
            modifier = Modifier.padding(horizontal = Spacing.Large, vertical = Spacing.Small),
        )
    }
}

/** The shortcut block, or the "Nothing to show" line when no block above it had anything either. */
@Composable
private fun ShortcutsOrNothing(
    blocks: RowPopupBlocks,
    onEvent: (AppPopupEvent) -> Unit,
    headingStyle: TextStyle,
    loadShortcutIcon: (suspend (shortcutId: String, sizePx: Int) -> ImageBitmap?)?,
) {
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    Column(Modifier.fillMaxWidth()) {
        ShortcutBlock(
            section = blocks.shortcuts,
            onEvent = onEvent,
            onCreateChoices = {},
            headingStyle = headingStyle,
            loadIcon = loadShortcutIcon,
        )
        AnimatedVisibility(
            visible = blocks.isEmpty,
            enter = fadeIn(effects) + expandVertically(spatial),
            exit = fadeOut(effects) + shrinkVertically(spatial),
            label = "row popup empty",
        ) {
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
private fun RowPopupContentPreview() {
    DastLauncherTheme {
        RowPopupContent(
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

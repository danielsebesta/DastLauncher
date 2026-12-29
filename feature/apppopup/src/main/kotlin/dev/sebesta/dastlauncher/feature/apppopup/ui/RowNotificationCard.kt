package dev.sebesta.dastlauncher.feature.apppopup.ui

import android.text.format.DateUtils
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Durations
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.ui.notifications.NoticeRuleButton
import dev.sebesta.dastlauncher.core.ui.notifications.rememberNoticeMenu
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.ReplyStatus
import dev.sebesta.dastlauncher.feature.apppopup.RowNotification
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationAction
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationReply
import dev.sebesta.dastlauncher.feature.apppopup.RowProgress
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import kotlin.math.abs
import dev.sebesta.dastlauncher.core.ui.R as UiR

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RowNotificationCard(
    notification: RowNotification,
    nowMillis: Long,
    onEvent: (AppPopupEvent) -> Unit,
    modifier: Modifier = Modifier,
    contained: Boolean = true,
    onArmDismiss: (String) -> Unit = { key -> onEvent(AppPopupEvent.DismissNotification(key)) },
    draft: ReplyDraft = remember(notification.key) { ReplyDraft() },
    replyStatus: ReplyStatus? = null,
    performed: String? = null,
) {
    val haptics = rememberDastHaptics()
    var refused by remember(notification.key) { mutableStateOf(false) }
    LaunchedEffect(refused) {
        if (refused) {
            delay(Durations.Confirmation)
            refused = false
        }
    }
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when {
                value == SwipeToDismissBoxValue.Settled -> true

                notification.clearable -> {
                    onArmDismiss(notification.key)
                    true
                }

                else -> {
                    if (!refused) haptics.perform(DastHaptic.Error)
                    refused = true
                    false
                }
            }
        },
    )
    LaunchedEffect(dismissState, notification.clearable) {
        snapshotFlow { dismissState.targetValue }.drop(1).collect { target ->
            if (notification.clearable && target != SwipeToDismissBoxValue.Settled) {
                haptics.perform(DastHaptic.GestureThreshold)
            }
        }
    }
    val inset = if (contained) {
        Modifier.padding(horizontal = Spacing.Large, vertical = Spacing.ExtraSmall)
    } else {
        Modifier
    }
    Box(modifier.fillMaxWidth().then(inset)) {
        SwipeToDismissBox(
            state = dismissState,
            modifier = Modifier.fillMaxWidth().testTag("notification-${notification.key}"),
            enableDismissFromStartToEnd = true,
            enableDismissFromEndToStart = true,
            backgroundContent = {},
        ) {
            NotificationBody(
                notification = notification,
                nowMillis = nowMillis,
                onEvent = onEvent,
                contained = contained,
                replyStatus = replyStatus,
                performed = performed,
                onDismiss = { onArmDismiss(notification.key) }.takeIf { notification.clearable },
                draft = draft,
                refused = refused,
                modifier = Modifier.fadeWhileSwiped(dismissState),
            )
        }
    }
}

@Composable
private fun Modifier.dismissAction(onDismiss: (() -> Unit)?): Modifier {
    if (onDismiss == null) return this
    val label = stringResource(R.string.apppopup_dismiss_notification)
    return semantics {
        customActions = listOf(
            CustomAccessibilityAction(label) {
                onDismiss()
                true
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
private fun Modifier.fadeWhileSwiped(state: SwipeToDismissBoxState): Modifier = graphicsLayer {
    val travelled = abs(state.offsetOrZero()) / size.width.coerceAtLeast(1f)
    alpha = 1f - travelled.coerceIn(0f, 1f) * SWIPED_FADE
}

@OptIn(ExperimentalMaterial3Api::class)
private fun SwipeToDismissBoxState.offsetOrZero(): Float = try {
    requireOffset()
} catch (_: IllegalStateException) {
    0f
}

private const val SWIPED_FADE = 0.7f

@Composable
private fun NotificationDetails(
    notification: RowNotification,
    nowMillis: Long,
    menu: (() -> Unit)?,
    refused: Boolean,
    textInset: Dp,
) {
    Column {
        Row(Modifier.fillMaxWidth()) {
            NotificationCardContent(notification, nowMillis, Modifier.weight(1f))
            if (menu != null) NoticeRuleButton(menu)
        }
        CantDismissHint(refused, Modifier.padding(start = textInset, end = Spacing.Large, top = Spacing.ExtraSmall))
        notification.progress?.let {
            NotificationProgress(it, Modifier.padding(start = textInset, end = Spacing.Large, top = Spacing.Small))
        }
    }
}

@Composable
private fun NotificationBody(
    notification: RowNotification,
    nowMillis: Long,
    onEvent: (AppPopupEvent) -> Unit,
    contained: Boolean,
    replyStatus: ReplyStatus?,
    performed: String?,
    onDismiss: (() -> Unit)?,
    draft: ReplyDraft,
    refused: Boolean,
    modifier: Modifier = Modifier,
) {
    val menu = rememberCardMenu(notification, onEvent)
    val open = { onEvent(AppPopupEvent.OpenNotification(notification.key)) }
    val reply = notification.reply
    ReplyFeedback(replyStatus)
    BackHandler(enabled = draft.isOpen, onBack = draft::close)
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    val textInset = if (notification.isFromSomeone) {
        Sizes.NotificationAvatar + Spacing.Medium
    } else {
        0.dp
    }
    val padding = PaddingValues(start = textInset, end = Spacing.Large)
    Column(
        modifier
            .fillMaxWidth()
            .clip(if (contained) MaterialTheme.shapes.large else RectangleShape)
            .background(
                with(MaterialTheme.colorScheme) { if (contained) surfaceContainerHighest else surfaceContainerHigh },
            )
            .dismissAction(onDismiss)
            .combinedClickable(
                onClickLabel = notification.title,
                role = Role.Button,
                onClick = open,
                onLongClick = menu,
                onLongClickLabel = stringResource(UiR.string.ui_rules_title),
            )
            .padding(start = Spacing.Large, top = Spacing.Medium, bottom = Spacing.Medium),
    ) {
        NotificationDetails(notification, nowMillis, menu, refused, textInset)
        AnimatedVisibility(
            visible = !draft.isOpen,
            enter = fadeIn(effects) + expandVertically(spatial),
            exit = fadeOut(effects) + shrinkVertically(spatial),
            label = "notification actions",
        ) {
            NotificationActionChips(
                actions = notification.actions,
                onAction = { onEvent(AppPopupEvent.NotificationAction(notification.key, it.id)) },
                onReply = draft::open.takeIf { reply?.freeForm == true && replyStatus != ReplyStatus.Sending },
                contentPadding = padding,
                modifier = Modifier.padding(top = Spacing.Small),
                performed = performed,
            )
        }
        if (reply != null) {
            NotificationReplyArea(
                reply = reply,
                draft = draft,
                status = replyStatus,
                onSend = { onEvent(AppPopupEvent.ReplyNotification(notification.key, reply.id, it)) },
                contentPadding = padding,
            )
        }
    }
}

@Composable
private fun ReplyFeedback(status: ReplyStatus?) {
    val haptics = rememberDastHaptics()
    LaunchedEffect(status) {
        when (status) {
            ReplyStatus.Sent -> haptics.perform(DastHaptic.Success)
            ReplyStatus.Failed -> haptics.perform(DastHaptic.Error)
            ReplyStatus.Sending, null -> Unit
        }
    }
}

internal fun relativeTime(postedAtMillis: Long, nowMillis: Long): String? =
    if (nowMillis - postedAtMillis < DateUtils.MINUTE_IN_MILLIS) {
        null
    } else {
        DateUtils.getRelativeTimeSpanString(
            postedAtMillis,
            nowMillis,
            DateUtils.MINUTE_IN_MILLIS,
            DateUtils.FORMAT_ABBREV_RELATIVE,
        ).toString()
    }

@Preview
@Composable
private fun RowNotificationCardPreview() {
    DastLauncherTheme {
        RowNotificationCard(
            notification = RowNotification(
                key = "a",
                title = "Alice",
                body = "On my way",
                postedAtMillis = 0,
                progress = RowProgress(fraction = 0.4f),
                actions = listOf(RowNotificationAction("mute", "Mute")),
                reply = RowNotificationReply("reply", "Reply", choices = listOf("On my way", "Be there soon")),
            ),
            nowMillis = 0,
            onEvent = {},
        )
    }
}

@Composable
private fun rememberCardMenu(
    notification: RowNotification,
    onEvent: (AppPopupEvent) -> Unit,
): (() -> Unit)? = rememberNoticeMenu(
    notification.options,
    onSnooze = if (notification.clearable) {
        { onEvent(AppPopupEvent.Snooze(notification.key, it)) }
    } else {
        null
    },
    onChange = { onEvent(AppPopupEvent.RuleChanged(it)) },
)

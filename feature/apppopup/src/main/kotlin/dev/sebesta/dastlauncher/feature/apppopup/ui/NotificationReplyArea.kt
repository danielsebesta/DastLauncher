package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.toSize
import dev.sebesta.dastlauncher.core.designsystem.motion.confirmationMotion
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.ReplyStatus
import dev.sebesta.dastlauncher.feature.apppopup.RowNotificationReply
import dev.sebesta.dastlauncher.feature.apppopup.logic.PopupMetrics
import kotlinx.coroutines.flow.collectLatest

@Composable
internal fun NotificationReplyArea(
    reply: RowNotificationReply,
    draft: ReplyDraft,
    status: ReplyStatus?,
    onSend: (String) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    val spatial = MaterialTheme.motionScheme.defaultSpatialSpec<IntSize>()
    Column(modifier.fillMaxWidth()) {
        if (status == ReplyStatus.Sending || status == ReplyStatus.Sent) {
            ReplyProgress(status, Modifier.padding(contentPadding))
            return@Column
        }
        AnimatedVisibility(
            visible = reply.choices.isNotEmpty() && draft.text.isEmpty(),
            enter = fadeIn(effects) + expandVertically(spatial),
            exit = fadeOut(effects) + shrinkVertically(spatial),
            label = "notification quick replies",
        ) {
            QuickReplies(
                choices = reply.choices,
                onChoice = { choice ->
                    if (reply.editChoices && reply.freeForm) {
                        draft.start(choice)
                    } else {
                        onSend(choice)
                    }
                },
                contentPadding = contentPadding,
            )
        }
        AnimatedVisibility(
            visible = draft.isOpen && reply.freeForm,
            enter = fadeIn(effects) + expandVertically(spatial),
            exit = fadeOut(effects) + shrinkVertically(spatial),
            label = "notification reply field",
        ) {
            ReplyField(
                label = reply.label,
                draft = draft,
                onSend = { draft.text.takeIf { it.isNotBlank() }?.let(onSend) },
                modifier = Modifier.padding(contentPadding),
            )
        }
    }
}

@Composable
private fun QuickReplies(choices: List<String>, onChoice: (String) -> Unit, contentPadding: PaddingValues) {
    val scroll = rememberScrollState()
    Row(
        modifier = Modifier
            .scrollFade(scroll, Spacing.ExtraExtraLarge, Orientation.Horizontal)
            .horizontalScroll(scroll)
            .padding(contentPadding),
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        choices.forEach { choice ->
            AssistChip(
                onClick = { onChoice(choice) },
                label = { Text(text = choice, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                shape = MaterialTheme.shapes.large,
            )
        }
    }
}

@Composable
private fun ReplyField(label: String, draft: ReplyDraft, onSend: () -> Unit, modifier: Modifier = Modifier) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(focus) { focus.requestFocus() }
    Row(
        modifier = modifier
            .keepClearOfKeyboard()
            .fillMaxWidth()
            .padding(top = Spacing.Small),
        horizontalArrangement = Arrangement.spacedBy(Spacing.ExtraSmall),
        verticalAlignment = Alignment.Bottom,
    ) {
        TextField(
            value = draft.text,
            onValueChange = { draft.text = it },
            modifier = Modifier
                .weight(1f)
                .focusRequester(focus)
                .onPreviewKeyEvent { event ->
                    val sends = event.key == Key.Enter && !event.isShiftPressed
                    if (sends && event.type == KeyEventType.KeyDown) onSend()
                    sends
                },
            placeholder = {
                Text(
                    text = label.ifBlank { stringResource(R.string.apppopup_reply_hint) },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            shape = MaterialTheme.shapes.extraLarge,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            ),
            maxLines = PopupMetrics.REPLY_FIELD_LINES,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Send,
            ),
            keyboardActions = KeyboardActions(onSend = { onSend() }),
        )
        FilledIconButton(
            onClick = onSend,
            enabled = draft.text.isNotBlank(),
            modifier = Modifier.padding(bottom = Spacing.ExtraSmall).size(Sizes.MinTouchTarget),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = stringResource(R.string.apppopup_send_reply),
            )
        }
    }
}

@Composable
private fun Modifier.keepClearOfKeyboard(): Modifier {
    val view = remember { BringIntoViewRequester() }
    var size by remember { mutableStateOf(Size.Zero) }
    val density = LocalDensity.current
    val keyboard = WindowInsets.ime
    val clearance = with(density) { Spacing.ExtraExtraLarge.toPx() }
    LaunchedEffect(view, keyboard, density, clearance) {
        snapshotFlow { keyboard.getBottom(density) to size }.collectLatest { (_, field) ->
            view.bringIntoView(Rect(0f, 0f, field.width, field.height + clearance))
        }
    }
    return bringIntoViewRequester(view).onSizeChanged { size = it.toSize() }
}

@Composable
private fun ReplyProgress(status: ReplyStatus, modifier: Modifier = Modifier) {
    val sent = status == ReplyStatus.Sent
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.MinTouchTarget)
            .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (sent) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                modifier = Modifier.size(Sizes.SmallIcon).confirmationMotion(confirmed = true, animateInitial = true),
                tint = MaterialTheme.colorScheme.primary,
            )
        } else {
            CircularProgressIndicator(Modifier.size(Sizes.SmallIcon), strokeWidth = Sizes.StrokeThick)
        }
        Text(
            text = stringResource(if (sent) R.string.apppopup_reply_sent else R.string.apppopup_sending_reply),
            style = MaterialTheme.typography.labelLarge,
            color = with(MaterialTheme.colorScheme) { if (sent) primary else onSurfaceVariant },
        )
    }
}

@Preview
@Composable
private fun NotificationReplyAreaPreview() {
    DastLauncherTheme {
        NotificationReplyArea(
            reply = RowNotificationReply("reply", "Reply", choices = listOf("On my way", "Be right there")),
            draft = remember { ReplyDraft().apply { start("See you") } },
            status = null,
            onSend = {},
            contentPadding = PaddingValues(),
        )
    }
}

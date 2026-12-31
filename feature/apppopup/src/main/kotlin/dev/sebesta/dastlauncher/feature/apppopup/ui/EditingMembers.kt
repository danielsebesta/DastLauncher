package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.zIndex
import dev.sebesta.dastlauncher.core.designsystem.haptics.DastHaptic
import dev.sebesta.dastlauncher.core.designsystem.haptics.rememberDastHaptics
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.FolderMember
import dev.sebesta.dastlauncher.feature.apppopup.R
import kotlinx.coroutines.launch

private const val LIFTED_SCALE = 1.03f

@Composable
internal fun EditingMembers(
    members: List<FolderMember>,
    onEvent: (AppPopupEvent) -> Unit,
    icon: @Composable (FolderMember) -> Unit,
    modifier: Modifier = Modifier,
) {
    val reorder = remember { MemberReorder() }
    val stored = members.map { it.id }
    LaunchedEffect(stored, reorder.draggedId) { reorder.sync(stored) }
    val shown = reorder.orderOf(members)
    val order = shown.map { it.id }
    Column(modifier.fillMaxWidth()) {
        shown.forEachIndexed { index, member ->
            key(member.id) {
                EditingMemberRow(
                    member = member,
                    order = order,
                    index = index,
                    reorder = reorder,
                    onEvent = onEvent,
                    icon = icon,
                )
            }
        }
    }
}

@Composable
private fun EditingMemberRow(
    member: FolderMember,
    order: List<String>,
    index: Int,
    reorder: MemberReorder,
    onEvent: (AppPopupEvent) -> Unit,
    icon: @Composable (FolderMember) -> Unit,
) {
    val origin = member.originText()
    val onto = { place: Int -> order.getOrNull(place)?.let { onEvent(AppPopupEvent.MoveMember(member.id, it)) } }
    Row(
        modifier = Modifier
            .carriedBy(reorder, member.id, index)
            .fillMaxWidth()
            .heightIn(min = Sizes.AppRowMinHeight)
            .padding(start = Spacing.Large, end = Spacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon(member)
        Text(
            text = member.name,
            modifier = Modifier.weight(1f).padding(start = Spacing.Medium),
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        IconButton(
            onClick = { onEvent(AppPopupEvent.RemoveMember(member.id)) },
            modifier = Modifier.speaksOrigin(origin),
        ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = stringResource(R.string.apppopup_remove_member, member.name),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        MemberDragHandle(
            name = member.name,
            onUp = if (index > 0) ({ onto(index - 1) }) else null,
            onDown = if (index < order.lastIndex) ({ onto(index + 1) }) else null,
            modifier = Modifier.speaksOrigin(origin).dragsMember(member.id, order, reorder) { taken ->
                onEvent(AppPopupEvent.MoveMember(member.id, taken))
            },
        )
    }
}

@Composable
private fun Modifier.carriedBy(reorder: MemberReorder, memberId: String, index: Int): Modifier {
    val lifted = reorder.draggedId == memberId
    val plate by animateColorAsState(
        targetValue = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = if (lifted) 1f else 0f),
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "lifted member",
    )
    return zIndex(if (lifted) 1f else 0f)
        .glidesToPlace(index, carried = lifted)
        .onSizeChanged { reorder.measured(memberId, it.height) }
        .graphicsLayer {
            translationY = reorder.offsetOf(memberId)
            val scale = if (lifted) LIFTED_SCALE else 1f
            scaleX = scale
            scaleY = scale
        }
        .clip(MaterialTheme.shapes.large)
        .drawBehind { drawRect(plate) }
}

@Composable
private fun MemberDragHandle(
    name: String,
    onUp: (() -> Unit)?,
    onDown: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(R.string.apppopup_move_member, name)
    val upLabel = stringResource(R.string.apppopup_move_up)
    val downLabel = stringResource(R.string.apppopup_move_down)
    Box(
        modifier = modifier
            .size(Sizes.MinTouchTarget)
            .onPreviewKeyEvent { event -> movedByKey(event, onUp, onDown) }
            .focusable()
            .semantics {
                contentDescription = description
                role = Role.Button
                customActions = listOfNotNull(onUp?.asAction(upLabel), onDown?.asAction(downLabel))
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.DragHandle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun Modifier.dragsMember(
    memberId: String,
    order: List<String>,
    reorder: MemberReorder,
    onDrop: (String) -> Unit,
): Modifier {
    val haptics by rememberUpdatedState(rememberDastHaptics())
    val shown by rememberUpdatedState(order)
    val drop by rememberUpdatedState(onDrop)
    val spatial by rememberUpdatedState(MaterialTheme.motionScheme.fastSpatialSpec<Float>())
    val scope = rememberCoroutineScope()
    return pointerInput(memberId, reorder) {
        val release = {
            reorder.drop()?.let(drop)
            scope.launch { reorder.settle(spatial) }
            Unit
        }
        detectVerticalDragGestures(
            onDragStart = {
                reorder.begin(memberId, shown)
                haptics.perform(DastHaptic.Snap)
            },
            onDragEnd = release,
            onDragCancel = release,
            onVerticalDrag = { change, amount ->
                change.consume()
                repeat(reorder.drag(amount)) { haptics.perform(DastHaptic.Snap) }
            },
        )
    }
}

private fun (() -> Unit).asAction(label: String) = CustomAccessibilityAction(label) {
    this()
    true
}

private fun movedByKey(event: KeyEvent, onUp: (() -> Unit)?, onDown: (() -> Unit)?): Boolean {
    val move = when (event.key) {
        Key.DirectionUp -> onUp
        Key.DirectionDown -> onDown
        else -> return false
    }
    if (event.type == KeyEventType.KeyUp) move?.invoke()
    return event.type == KeyEventType.KeyDown || move != null
}

@Preview
@Composable
private fun EditingMembersPreview() {
    DastLauncherTheme {
        EditingMembers(
            members = listOf("Maps", "Music").map { name ->
                FolderMember(id = name, name = name, kind = FolderMember.Kind.App, profile = ProfileKind.Personal)
            },
            onEvent = {},
            icon = { LetterIcon(label = it.name, profile = it.profile) },
        )
    }
}

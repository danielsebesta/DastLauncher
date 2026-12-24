package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.StatusTag
import dev.sebesta.dastlauncher.core.designsystem.illustration.Illustration
import dev.sebesta.dastlauncher.core.designsystem.illustration.IllustrationImage
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.FolderMember
import dev.sebesta.dastlauncher.feature.apppopup.R
import dev.sebesta.dastlauncher.feature.apppopup.logic.HeaderTag
import dev.sebesta.dastlauncher.feature.apppopup.logic.visibleMembers

@Composable
internal fun FolderMemberBlock(
    members: List<FolderMember>,
    editing: Boolean,
    onEvent: (AppPopupEvent) -> Unit,
    onAddApps: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    memberIcon: (@Composable (FolderMember) -> Unit)? = null,
) {
    val icon: @Composable (FolderMember) -> Unit = memberIcon ?: { LetterIcon(label = it.name, profile = it.profile) }
    val shown = visibleMembers(members)
    val effects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    AnimatedContent(
        targetState = editing,
        modifier = modifier.fillMaxWidth(),
        transitionSpec = { fadeIn(effects) togetherWith fadeOut(effects) },
        label = "folder members mode",
    ) { isEditing ->
        Column(Modifier.fillMaxWidth()) {
            if (isEditing) {
                for (index in shown.indices) {
                    EditingMemberRow(
                        member = shown[index],
                        index = index,
                        last = index == shown.lastIndex,
                        onEvent = onEvent,
                        icon = icon,
                    )
                }
                PopupRow(
                    label = stringResource(R.string.apppopup_add_apps),
                    click = RowClick(onClick = onAddApps),
                    leading = { Icon(Icons.Filled.Add, contentDescription = null) },
                )
                Button(
                    onClick = onDone,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Spacing.Large),
                ) {
                    Text(text = stringResource(R.string.apppopup_done))
                }
            } else {
                if (shown.isEmpty()) {
                    IllustrationImage(
                        Illustration.EmptyFolder,
                        Modifier.align(Alignment.CenterHorizontally).size(Sizes.Illustration),
                    )
                }
                for (member in shown) MemberRow(member = member, onEvent = onEvent, icon = icon)
            }
        }
    }
}

@Composable
internal fun memberCountText(count: Int): String = pluralStringResource(R.plurals.apppopup_member_count, count, count)

@Composable
private fun MemberRow(
    member: FolderMember,
    onEvent: (AppPopupEvent) -> Unit,
    icon: @Composable (FolderMember) -> Unit,
    modifier: Modifier = Modifier,
) {
    val options = stringResource(
        if (member.kind == FolderMember.Kind.App) R.string.apppopup_app_options else R.string.apppopup_shortcut_options,
    )
    Column(modifier.fillMaxWidth()) {
        PopupRow(
            label = member.name,
            supporting = member.preview,
            click = RowClick(
                onClick = { onEvent(AppPopupEvent.LaunchMember(member.id)) },
                onLongClick = { onEvent(AppPopupEvent.OpenMember(member.id)) },
                onLongClickLabel = options,
            ),
            leading = { icon(member) },
        )
        MemberTags(
            member = member,
            modifier = Modifier.padding(start = Spacing.ExtraExtraLarge, bottom = Spacing.Small),
        )
    }
}

@Composable
private fun EditingMemberRow(
    member: FolderMember,
    index: Int,
    last: Boolean,
    onEvent: (AppPopupEvent) -> Unit,
    icon: @Composable (FolderMember) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth().padding(horizontal = Spacing.Large, vertical = Spacing.Small)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MemberDragHandle(
                memberId = member.id,
                index = index,
                last = last,
                onMove = { up -> onEvent(AppPopupEvent.MoveMember(member.id, up)) },
            )
            icon(member)
            Text(
                text = member.name,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = Spacing.Medium),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        FlowRow {
            if (index > 0) {
                TextButton(onClick = { onEvent(AppPopupEvent.MoveMember(member.id, up = true)) }) {
                    Text(text = stringResource(R.string.apppopup_move_up))
                }
            }
            if (!last) {
                TextButton(onClick = { onEvent(AppPopupEvent.MoveMember(member.id, up = false)) }) {
                    Text(text = stringResource(R.string.apppopup_move_down))
                }
            }
            TextButton(onClick = { onEvent(AppPopupEvent.RemoveMember(member.id)) }) {
                Text(text = stringResource(R.string.apppopup_remove))
            }
        }
    }
}

@Composable
private fun MemberDragHandle(
    memberId: String,
    index: Int,
    last: Boolean,
    onMove: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val move by rememberUpdatedState(onMove)
    val description = stringResource(R.string.apppopup_reorder)
    val onMoveKey = moveKeyHandler(index, last, move)
    val moveUpLabel = stringResource(R.string.apppopup_move_up)
    val moveDownLabel = stringResource(R.string.apppopup_move_down)
    Box(
        modifier = modifier
            .size(Sizes.MinTouchTarget)
            .focusable()
            .onPreviewKeyEvent(onMoveKey)
            .pointerInput(memberId) {
                var accumulated = 0f
                val threshold = Sizes.AppRowMinHeight.toPx()
                detectVerticalDragGestures(
                    onDragEnd = { accumulated = 0f },
                    onVerticalDrag = { _, amount ->
                        accumulated += amount
                        val movedUp = accumulated <= -threshold
                        val movedDown = accumulated >= threshold
                        if (movedUp || movedDown) {
                            move(movedUp)
                            accumulated = 0f
                        }
                    },
                )
            }
            .semantics {
                contentDescription = description
                role = Role.Button
                customActions = buildList {
                    if (index > 0) {
                        add(
                            CustomAccessibilityAction(moveUpLabel) {
                                move(true)
                                true
                            },
                        )
                    }
                    if (!last) {
                        add(
                            CustomAccessibilityAction(moveDownLabel) {
                                move(false)
                                true
                            },
                        )
                    }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = Icons.Filled.DragHandle, contentDescription = null)
    }
}

private fun moveKeyHandler(index: Int, last: Boolean, move: (Boolean) -> Unit): (KeyEvent) -> Boolean = { event ->
    val swallowedDown = event.type == KeyEventType.KeyDown &&
        (event.key == Key.DirectionUp || event.key == Key.DirectionDown)
    if (swallowedDown) {
        true
    } else if (event.type != KeyEventType.KeyUp) {
        false
    } else {
        when (event.key) {
            Key.DirectionUp -> if (index > 0) {
                move(true)
                true
            } else {
                false
            }

            Key.DirectionDown -> if (!last) {
                move(false)
                true
            } else {
                false
            }

            else -> false
        }
    }
}

@Composable
private fun MemberTags(
    member: FolderMember,
    modifier: Modifier = Modifier,
) {
    val tags = member.headerTags()
    if (tags.isEmpty()) return
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        CompositionLocalProvider(
            LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant,
        ) {
            for (tag in tags) StatusTag(icon = tag.memberIcon(), text = tag.memberLabel())
        }
    }
}

private fun FolderMember.headerTags(): List<HeaderTag> = buildList {
    if (paused) add(HeaderTag.Paused)
    if (suspended) add(HeaderTag.Suspended)
    if (archived) add(HeaderTag.Archived)
    if (hidden) add(HeaderTag.Hidden)
}

@Composable
private fun HeaderTag.memberLabel(): String = when (this) {
    HeaderTag.Paused -> stringResource(R.string.apppopup_tag_paused)
    HeaderTag.Suspended -> stringResource(R.string.apppopup_tag_suspended)
    HeaderTag.Archived -> stringResource(R.string.apppopup_tag_archived)
    HeaderTag.Hidden -> stringResource(R.string.apppopup_tag_hidden)
}

@Preview
@Composable
private fun FolderMemberBlockPreview() {
    DastLauncherTheme {
        FolderMemberBlock(
            members = listOf(
                FolderMember(
                    id = "maps",
                    name = "Maps",
                    kind = FolderMember.Kind.App,
                    profile = ProfileKind.Personal,
                ),
            ),
            editing = false,
            onEvent = {},
            onAddApps = {},
            onDone = {},
        )
    }
}

private fun HeaderTag.memberIcon() = when (this) {
    HeaderTag.Paused -> Icons.Filled.Pause
    HeaderTag.Suspended -> Icons.Filled.HourglassEmpty
    HeaderTag.Archived -> Icons.Filled.Archive
    HeaderTag.Hidden -> Icons.Filled.VisibilityOff
}

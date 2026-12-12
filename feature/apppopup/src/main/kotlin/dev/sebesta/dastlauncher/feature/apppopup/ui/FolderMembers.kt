package dev.sebesta.dastlauncher.feature.apppopup.ui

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
import androidx.compose.material.icons.filled.FiberNew
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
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
) {
    val shown = visibleMembers(members)
    Column(modifier.fillMaxWidth()) {
        if (editing) {
            for (index in shown.indices) {
                EditingMemberRow(
                    member = shown[index],
                    index = index,
                    last = index == shown.lastIndex,
                    onEvent = onEvent,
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
            for (member in shown) MemberRow(member = member, onEvent = onEvent)
        }
    }
}

@Composable
internal fun memberCountText(count: Int): String = pluralStringResource(R.plurals.apppopup_member_count, count, count)

@Composable
private fun MemberRow(
    member: FolderMember,
    onEvent: (AppPopupEvent) -> Unit,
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
            leading = { LetterIcon(label = member.name, profile = member.profile) },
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
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth().padding(horizontal = Spacing.Large, vertical = Spacing.Small)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MemberDragHandle(memberId = member.id, onMove = { up -> onEvent(AppPopupEvent.MoveMember(member.id, up)) })
            LetterIcon(label = member.name, profile = member.profile)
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
    onMove: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val move by rememberUpdatedState(onMove)
    val description = stringResource(R.string.apppopup_reorder)
    Box(
        modifier = modifier
            .size(Sizes.MinTouchTarget)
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
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(imageVector = Icons.Filled.DragHandle, contentDescription = null)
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
        for (tag in tags) StatusChip(icon = tag.memberIcon(), text = tag.memberLabel())
    }
}

private fun FolderMember.headerTags(): List<HeaderTag> = buildList {
    if (paused) add(HeaderTag.Paused)
    if (suspended) add(HeaderTag.Suspended)
    if (archived) add(HeaderTag.Archived)
    if (hidden) add(HeaderTag.Hidden)
    if (isNew) add(HeaderTag.New)
}

@Composable
private fun HeaderTag.memberLabel(): String = when (this) {
    HeaderTag.Paused -> stringResource(R.string.apppopup_tag_paused)
    HeaderTag.Suspended -> stringResource(R.string.apppopup_tag_suspended)
    HeaderTag.Archived -> stringResource(R.string.apppopup_tag_archived)
    HeaderTag.Hidden -> stringResource(R.string.apppopup_tag_hidden)
    HeaderTag.New -> stringResource(R.string.apppopup_tag_new)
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
    HeaderTag.New -> Icons.Filled.FiberNew
}

package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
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
                EditingMembers(members = shown, onEvent = onEvent, icon = icon)
                PopupRow(
                    label = stringResource(R.string.apppopup_add_apps),
                    click = RowClick(onClick = onAddApps),
                    leading = { PopupRowIcon(imageVector = Icons.Filled.Add, slot = Sizes.AppIcon) },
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

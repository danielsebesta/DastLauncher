package dev.sebesta.dastlauncher.feature.apppopup.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Spacing
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.input.onContextMenuKey
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.FolderMember
import dev.sebesta.dastlauncher.feature.apppopup.FolderMemberSwipe
import dev.sebesta.dastlauncher.feature.apppopup.R

@Composable
internal fun FolderMemberRow(
    member: FolderMember,
    onEvent: (AppPopupEvent) -> Unit,
    icon: @Composable (FolderMember) -> Unit,
    modifier: Modifier = Modifier,
    swipe: FolderMemberSwipe? = null,
) {
    val options = stringResource(
        if (member.kind == FolderMember.Kind.App) R.string.apppopup_app_options else R.string.apppopup_shortcut_options,
    )
    val row = rememberMemberRowSwipe(member, onEvent)
    val popupLabel = swipe?.popupActionLabel?.takeIf { member.kind == FolderMember.Kind.App }
    val actions = remember(row, popupLabel) {
        listOfNotNull(
            popupLabel?.let { label ->
                CustomAccessibilityAction(label) {
                    row.openPopup(held = false)
                    true
                }
            },
        )
    }
    val origin = member.ownerName?.let { stringResource(R.string.apppopup_shortcut_of, it) }
    Column(modifier.fillMaxWidth().memberSwipe(row, member.kind, swipe)) {
        PopupRow(
            label = member.name,
            supporting = member.preview,
            click = RowClick(
                onClick = { onEvent(AppPopupEvent.LaunchMember(member.id)) },
                onLongClick = { onEvent(AppPopupEvent.OpenMember(member.id)) },
                onLongClickLabel = options,
            ),
            leading = { icon(member) },
            modifier = if (actions.isEmpty()) {
                Modifier.semantics { if (origin != null) stateDescription = origin }
            } else {
                Modifier.onContextMenuKey { row.openPopup(held = false) }.semantics { customActions = actions }
            },
        )
        MemberTags(
            member = member,
            modifier = Modifier.padding(start = Spacing.ExtraExtraLarge, bottom = Spacing.Small),
        )
    }
}

@Preview
@Composable
private fun FolderMemberRowPreview() {
    DastLauncherTheme {
        FolderMemberRow(
            member = FolderMember(
                id = "maps",
                name = "Maps",
                kind = FolderMember.Kind.App,
                profile = ProfileKind.Personal,
                paused = true,
            ),
            onEvent = {},
            icon = { LetterIcon(label = it.name, profile = it.profile) },
            swipe = FolderMemberSwipe(popupActionLabel = "Notifications and shortcuts", thumbSide = ThumbSide.Right),
        )
    }
}

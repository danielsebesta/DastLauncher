package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.ProfileBadge
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.data.widgets.PopupWidgetOwner
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupScreen
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupUiState
import dev.sebesta.dastlauncher.feature.apppopup.FolderMember
import dev.sebesta.dastlauncher.feature.apppopup.FolderSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.PopupPage
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeFolderEvent
import dev.sebesta.dastlauncher.feature.home.PopupWidgets
import dev.sebesta.dastlauncher.core.designsystem.R as DesignSystemR
import dev.sebesta.dastlauncher.core.ui.AppIcon as PlainAppIcon

/**
 * The Folder popup of `:feature:apppopup`, opened by a folder row: the folder's apps, with Rename, Edit members and
 * Delete folder. It is the centred card the Row popup is too (app-popup rules 35 to 40 and 54): 28 dp corners, equal
 * margins, over the same scrim. With [popupWidgets] it also holds the folder's one widget and an "Add widget" row
 * (parity W8).
 */
@Composable
internal fun HomeFolderSheet(
    content: FolderSheetContent?,
    thumbSide: ThumbSide,
    onEvent: (HomeEvent) -> Unit,
    popupWidgets: PopupWidgets? = null,
) {
    var retained by remember { mutableStateOf(content) }
    if (content != null) retained = content
    val active = retained ?: return
    val widgetOwner = remember(active.folderId) {
        active.folderId.toLongOrNull()?.let(PopupWidgetOwner::Folder)
    }
    val adjusted = if (popupWidgets != null && widgetOwner != null) {
        active.copy(
            hasWidget = popupWidgets.hasWidget(widgetOwner),
            canAddWidget = popupWidgets.offersWidgets(widgetOwner),
        )
    } else {
        active
    }
    val state = remember(adjusted, thumbSide) {
        AppPopupUiState(PopupPage.Folder(adjusted), thumbSide)
    }
    AppPopupScreen(
        state = state,
        onEvent = { event ->
            if (event == AppPopupEvent.AddWidget && widgetOwner != null) {
                popupWidgets?.openPicker(widgetOwner)
            } else {
                onEvent(HomeFolderEvent.Sheet(event))
            }
        },
        visible = content != null,
        onExit = { if (content == null) retained = null },
        memberIcon = { member -> FolderMemberIcon(member) },
        folderWidget = if (popupWidgets != null && widgetOwner != null) {
            { popupWidgets.slot(widgetOwner) }
        } else {
            null
        },
    )
}

/** A member's own icon at the size and with the badge of its favourite row (app-popup rule 36). */
@Composable
private fun FolderMemberIcon(member: FolderMember) {
    val id = entryIdOf(member.id)
    val badge: (@Composable () -> Unit)? = when (member.profile) {
        ProfileKind.Work, ProfileKind.Clone -> {
            { ProfileBadge(painter = painterResource(DesignSystemR.drawable.designsystem_ic_work)) }
        }

        ProfileKind.Private -> {
            { ProfileBadge(painter = rememberVectorPainter(Icons.Outlined.Lock)) }
        }

        ProfileKind.Personal -> null
    }
    if (id != null) {
        AppIcon(id = id, label = member.name, size = Sizes.AppIcon, badge = badge, desaturated = member.suspended)
    } else {
        PlainAppIcon(
            label = member.name,
            size = Sizes.AppIcon,
            badge = badge,
            desaturated = member.suspended,
            showLetter = true,
        )
    }
}

@Preview
@Composable
private fun HomeFolderSheetPreview() {
    DastLauncherTheme {
        HomeFolderSheet(
            content = FolderSheetContent(
                folderId = "1",
                name = "Work",
                members = listOf("Docs", "Drive", "Tasks").map { name ->
                    FolderMember(id = name, name = name, kind = FolderMember.Kind.App, profile = ProfileKind.Personal)
                },
            ),
            thumbSide = ThumbSide.Right,
            onEvent = {},
        )
    }
}

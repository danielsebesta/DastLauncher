package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.ThumbSide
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

/**
 * The Folder popup of `:feature:apppopup`, opened by a folder row: the folder's apps, with Rename, Edit members and
 * Delete folder. It is the centred card the Row popup is too (app-popup rules 35 to 40 and 54): 28 dp corners, equal
 * margins, over the same scrim. With [popupWidgets] it also holds the folder's one widget and an "Add widget" row
 * (parity W8).
 */
@Composable
internal fun HomeFolderSheet(
    content: FolderSheetContent,
    thumbSide: ThumbSide,
    onEvent: (HomeEvent) -> Unit,
    popupWidgets: PopupWidgets? = null,
) {
    val widgetOwner = remember(content.folderId) {
        content.folderId.toLongOrNull()?.let(PopupWidgetOwner::Folder)
    }
    val adjusted = if (popupWidgets != null && widgetOwner != null) {
        content.copy(
            hasWidget = popupWidgets.hasWidget(widgetOwner),
            canAddWidget = popupWidgets.offersWidgets(widgetOwner),
        )
    } else {
        content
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
        folderWidget = if (popupWidgets != null && widgetOwner != null) {
            { popupWidgets.slot(widgetOwner) }
        } else {
            null
        },
    )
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

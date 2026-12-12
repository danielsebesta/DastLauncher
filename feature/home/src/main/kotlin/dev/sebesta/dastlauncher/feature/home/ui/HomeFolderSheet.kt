package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupScreen
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupUiState
import dev.sebesta.dastlauncher.feature.apppopup.FolderMember
import dev.sebesta.dastlauncher.feature.apppopup.FolderSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.PopupPage
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeFolderEvent
import dev.sebesta.dastlauncher.feature.home.data.ThumbSide

/**
 * The Folder sheet of `:feature:apppopup`, opened by a folder row: the folder's apps, with Rename, Edit members and
 * Delete folder. It is the sheet the app-popup spec describes (rules 35 to 40), at 28 dp corners on
 * `surfaceContainer` like every sheet (home design brief 6).
 */
@Composable
internal fun HomeFolderSheet(
    content: FolderSheetContent,
    thumbSide: ThumbSide,
    onEvent: (HomeEvent) -> Unit,
) {
    val state = remember(content, thumbSide) {
        AppPopupUiState(PopupPage.Folder(content), thumbSide.toSheetSide())
    }
    AppPopupScreen(state = state, onEvent = { onEvent(HomeFolderEvent.Sheet(it)) })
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

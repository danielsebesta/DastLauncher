package dev.sebesta.dastlauncher.feature.home.ui

import android.graphics.drawable.Drawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.launch.IconPlace
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupScreen
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupUiState
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetTokens
import dev.sebesta.dastlauncher.feature.apppopup.FolderSummary
import dev.sebesta.dastlauncher.feature.apppopup.IconSelection
import dev.sebesta.dastlauncher.feature.apppopup.PopupPage
import dev.sebesta.dastlauncher.feature.apppopup.ShortcutSheetContent
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeShortcut
import dev.sebesta.dastlauncher.feature.home.ShortcutRowIcon
import dev.sebesta.dastlauncher.feature.home.ShortcutSheetActionName
import dev.sebesta.dastlauncher.feature.home.ShortcutSheetOriginState
import dev.sebesta.dastlauncher.feature.home.ShortcutSheetState
import dev.sebesta.dastlauncher.feature.home.data.PreviewData
import dev.sebesta.dastlauncher.feature.home.toStoredChoice

@Composable
internal fun HomeShortcutSheet(
    state: ShortcutSheetState,
    thumbSide: ThumbSide,
    onEvent: (HomeEvent) -> Unit,
    loadShortcutRowIcon: (suspend (HomeShortcut, Int) -> ShortcutRowIcon?)?,
    loadIconPackPreview: (suspend (String) -> Drawable?)? = null,
) {
    val shortcut = state.shortcut
    val content = remember(state) { state.toSheetContent() }
    val popupState = remember(content, thumbSide) {
        AppPopupUiState(page = PopupPage.Shortcut(content), thumbSide = thumbSide)
    }
    AppPopupScreen(
        state = popupState,
        onEvent = { event -> event.toHomeEvent(shortcut, onEvent) },
        loadIconPackPreview = loadIconPackPreview,
        shortcutIcon = {
            ShortcutIcon(
                shortcut = shortcut,
                load = loadShortcutRowIcon,
                place = IconPlace.Sheet,
                size = AppSheetTokens.HeaderIcon,
            )
        },
    )
}

private fun ShortcutSheetState.toSheetContent(): ShortcutSheetContent = ShortcutSheetContent(
    shortcutId = shortcut.stableKey,
    shownName = shortcut.label,
    systemLabel = shortcut.systemLabel,
    appName = shortcut.ownerLabel.orEmpty(),
    appEntryId = shortcut.ownerStableId,
    profile = shortcut.profileKind,
    hasCustomIcon = iconPicker.selection !is IconSelection.System,
    folders = folders.map { folder ->
        FolderSummary(
            id = folder.id.toString(),
            name = folder.name,
            containsTarget = folder.isMember,
        )
    },
    isFavourite = isFavourite,
    isListed = shortcut.isListed,
    canOpenOwnerSheet = shortcut.ownerEntry != null,
    originFolderId = (origin as? ShortcutSheetOriginState.Folder)?.folderId?.toString(),
    iconPicker = iconPicker,
)

private fun AppPopupEvent.toHomeEvent(
    shortcut: HomeShortcut,
    onEvent: (HomeEvent) -> Unit,
) {
    when (this) {
        AppPopupEvent.Close -> onEvent(HomeEvent.ShortcutOptionsDismissed)

        is AppPopupEvent.LaunchShortcut -> onEvent(HomeEvent.ShortcutRowLaunchRequested(shortcut, bounds = null))

        is AppPopupEvent.Rename -> onEvent(HomeEvent.ShortcutRename(name))

        AppPopupEvent.ResetName -> onEvent(HomeEvent.ShortcutRename(""))

        is AppPopupEvent.ChooseIcon -> choice.toStoredChoice()?.let { onEvent(HomeEvent.ShortcutChangeIcon(it)) }

        AppPopupEvent.ResetIcon -> onEvent(HomeEvent.ShortcutChangeIcon(PerAppIconChoice.Automatic))

        is AppPopupEvent.FolderMembership -> folderId.toLongOrNull()?.let {
            onEvent(HomeEvent.ShortcutFolderMembershipChanged(it, member))
        }

        is AppPopupEvent.CreateFolder -> onEvent(HomeEvent.ShortcutFolderCreated(name))

        else -> onEvent.toShortcutActionEvent(this)
    }
}

private fun ((HomeEvent) -> Unit).toShortcutActionEvent(event: AppPopupEvent) {
    val action = when (event) {
        AppPopupEvent.OpenOwningApp -> ShortcutSheetActionName.OpenOwnerSheet
        AppPopupEvent.AddToFavourites -> ShortcutSheetActionName.AddToFavourites
        AppPopupEvent.RemoveFromFavourites -> ShortcutSheetActionName.RemoveFromFavourites
        AppPopupEvent.RemoveFromFolder -> ShortcutSheetActionName.RemoveFromFolder
        AppPopupEvent.RemoveFromList -> ShortcutSheetActionName.RemoveFromList
        else -> null
    } ?: return
    invoke(HomeEvent.ShortcutSheetActionChosen(action))
}

private val HomeShortcut.ownerStableId: String
    get() = ownerEntry?.let { "${it.id.profileSerial}/${it.id.packageName}/${it.id.activityName}" }.orEmpty()

@Preview(widthDp = 360)
@Composable
private fun HomeShortcutSheetPreview() {
    DastLauncherTheme {
        HomeShortcutSheet(
            state = ShortcutSheetState(PreviewData.previewShortcut, isFavourite = true),
            thumbSide = ThumbSide.Right,
            onEvent = {},
            loadShortcutRowIcon = null,
        )
    }
}

@Preview(widthDp = 360, fontScale = 2f)
@Composable
private fun HomeShortcutSheetLargeFontPreview() {
    DastLauncherTheme {
        HomeShortcutSheet(
            state = ShortcutSheetState(
                PreviewData.previewShortcut.copy(label = "A very long progressive web app name"),
                isFavourite = false,
            ),
            thumbSide = ThumbSide.Right,
            onEvent = {},
            loadShortcutRowIcon = null,
        )
    }
}

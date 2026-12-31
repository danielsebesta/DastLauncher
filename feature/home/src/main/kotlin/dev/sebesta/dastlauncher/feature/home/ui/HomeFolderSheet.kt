package dev.sebesta.dastlauncher.feature.home.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.tooling.preview.Preview
import dev.sebesta.dastlauncher.core.designsystem.component.ProfileBadge
import dev.sebesta.dastlauncher.core.designsystem.theme.DastLauncherTheme
import dev.sebesta.dastlauncher.core.designsystem.theme.Sizes
import dev.sebesta.dastlauncher.core.gestures.GestureAction
import dev.sebesta.dastlauncher.core.gestures.GestureBindings
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.model.ThumbSide
import dev.sebesta.dastlauncher.core.ui.launch.IconPlace
import dev.sebesta.dastlauncher.core.ui.launch.launchIcon
import dev.sebesta.dastlauncher.data.icons.AppIcon
import dev.sebesta.dastlauncher.data.widgets.PopupWidgetOwner
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupEvent
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupScreen
import dev.sebesta.dastlauncher.feature.apppopup.AppPopupUiState
import dev.sebesta.dastlauncher.feature.apppopup.FolderMember
import dev.sebesta.dastlauncher.feature.apppopup.FolderMemberSwipe
import dev.sebesta.dastlauncher.feature.apppopup.FolderSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.PopupPage
import dev.sebesta.dastlauncher.feature.home.HomeEvent
import dev.sebesta.dastlauncher.feature.home.HomeFolderEvent
import dev.sebesta.dastlauncher.feature.home.HomeShortcut
import dev.sebesta.dastlauncher.feature.home.PopupWidgets
import dev.sebesta.dastlauncher.feature.home.R
import dev.sebesta.dastlauncher.feature.home.ShortcutRowIcon
import dev.sebesta.dastlauncher.core.designsystem.R as DesignSystemR
import dev.sebesta.dastlauncher.core.ui.AppIcon as PlainAppIcon
import dev.sebesta.dastlauncher.feature.apppopup.R as PopupR

@Composable
internal fun HomeFolderSheet(
    content: FolderSheetContent?,
    thumbSide: ThumbSide,
    onEvent: (HomeEvent) -> Unit,
    popupWidgets: PopupWidgets? = null,
    apps: List<AppSection> = emptyList(),
    gestures: GestureBindings = GestureBindings.Defaults,
    covered: Boolean = false,
    shortcuts: Map<String, HomeShortcut> = emptyMap(),
    loadShortcutIcon: (suspend (HomeShortcut, Int) -> ShortcutRowIcon?)? = null,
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
            canAddWidget = popupWidgets.offersWidgets(),
        )
    } else {
        active
    }
    val state = remember(adjusted, thumbSide) {
        AppPopupUiState(PopupPage.Folder(adjusted), thumbSide)
    }
    val popupLabel = stringResource(R.string.home_app_action_row_popup)
    val memberSwipe = remember(popupLabel, thumbSide, gestures) {
        FolderMemberSwipe(
            popupActionLabel = popupLabel,
            thumbSide = thumbSide,
            towardThumb = gestures.rowSwipeTowardThumb != GestureAction.Nothing,
            towardOther = gestures.rowSwipeTowardOther != GestureAction.Nothing,
        )
    }
    AppPopupScreen(
        state = state,
        modifier = if (covered) Modifier.clearAndSetSemantics {} else Modifier,
        onEvent = { event ->
            if (event == AppPopupEvent.AddWidget && widgetOwner != null) {
                popupWidgets?.openPicker(widgetOwner)
            } else {
                onEvent(HomeFolderEvent.Sheet(event))
            }
        },
        visible = content != null,
        onExit = { if (content == null) retained = null },
        memberIcon = { member -> FolderMemberIcon(member, shortcuts[member.id], loadShortcutIcon) },
        appPicker = { onDone -> FolderAppPicker(active, apps, onEvent, onDone) },
        memberSwipe = memberSwipe,
        folderWidget = if (popupWidgets != null && widgetOwner != null) {
            { popupWidgets.slot(widgetOwner) }
        } else {
            null
        },
    )
}

@Composable
private fun FolderAppPicker(
    folder: FolderSheetContent,
    apps: List<AppSection>,
    onEvent: (HomeEvent) -> Unit,
    onDone: () -> Unit,
) {
    AppPickerSheet(
        title = stringResource(PopupR.string.apppopup_add_apps),
        sections = apps,
        chosen = remember(folder.members) { folder.members.mapTo(HashSet()) { it.id } },
        onToggle = { app, member ->
            onEvent(HomeFolderEvent.Sheet(AppPopupEvent.CandidateMembership(rowId(app.id), member)))
        },
        onDismiss = onDone,
    )
}

@Composable
private fun FolderMemberIcon(
    member: FolderMember,
    shortcut: HomeShortcut?,
    loadShortcutIcon: (suspend (HomeShortcut, Int) -> ShortcutRowIcon?)?,
) {
    if (shortcut == null) {
        FolderAppIcon(member)
    } else {
        ShortcutIcon(
            shortcut = shortcut,
            load = loadShortcutIcon,
            place = IconPlace.Folder,
            size = Sizes.AppIcon,
            corner = ShortcutIconCorner.Origin,
        )
    }
}

@Composable
private fun FolderAppIcon(member: FolderMember) {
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
        AppIcon(
            id = id,
            label = member.name,
            modifier = Modifier.launchIcon(id, IconPlace.Folder),
            size = Sizes.AppIcon,
            badge = badge,
            desaturated = member.suspended,
        )
    } else {
        PlainAppIcon(
            label = member.name,
            modifier = Modifier.launchIcon(member.id, IconPlace.Folder),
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

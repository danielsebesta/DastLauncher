package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Composable
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.core.testing.ScreenshotVariant
import dev.sebesta.dastlauncher.data.icons.conversion.IconConversion
import dev.sebesta.dastlauncher.feature.apppopup.IconPickerModel
import dev.sebesta.dastlauncher.feature.apppopup.IconSelection
import dev.sebesta.dastlauncher.feature.apppopup.logic.SheetAction
import dev.sebesta.dastlauncher.feature.apppopup.ui.AddAppsPage
import dev.sebesta.dastlauncher.feature.apppopup.ui.AdjustIconPage
import dev.sebesta.dastlauncher.feature.apppopup.ui.AppSheetOptionGroups
import dev.sebesta.dastlauncher.feature.apppopup.ui.AppSheetPage
import dev.sebesta.dastlauncher.feature.apppopup.ui.CreateShortcutPage
import dev.sebesta.dastlauncher.feature.apppopup.ui.EditPage
import dev.sebesta.dastlauncher.feature.apppopup.ui.EditRequest
import dev.sebesta.dastlauncher.feature.apppopup.ui.FolderMemberBlock
import dev.sebesta.dastlauncher.feature.apppopup.ui.FolderPickerPage
import dev.sebesta.dastlauncher.feature.apppopup.ui.HidePage
import dev.sebesta.dastlauncher.feature.apppopup.ui.IconPickerPage
import dev.sebesta.dastlauncher.feature.apppopup.ui.LetterIcon
import dev.sebesta.dastlauncher.feature.apppopup.ui.NewFolderPage
import dev.sebesta.dastlauncher.feature.apppopup.ui.PopupContentPage

internal enum class AppSheetScene(val render: @Composable () -> Unit) {
    AppFull({
        AppSheetPage(content = appContent(), onEvent = {}, onOverlay = {})
    }),
    AppWorkPaused({
        AppSheetPage(
            content = appContent(
                profile = ProfileKind.Work,
                profileLabel = "Work",
                workPaused = true,
            ),
            onEvent = {
            },
            onOverlay = {},
        )
    }),
    AppPrivateSpace({
        AppSheetPage(content = appContent(profile = ProfileKind.Private), onEvent = {}, onOverlay = {})
    }),
    AppSuspended({
        AppSheetPage(content = appContent(suspended = true, suspendedReason = "the system"), onEvent = {
        }, onOverlay = {})
    }),
    AppAccessOff({
        AppSheetPage(
            content = appContent().copy(notificationAccessOff = true),
            onEvent = {},
            onOverlay = {},
        )
    }),
    AppNotifications({
        AppSheetPage(
            content = appContent().copy(
                activeNotifications = listOf(
                    RowNotification(key = "a", title = "Alice", body = "On my way", postedAtMillis = 0),
                ),
            ),
            onEvent = {},
            onOverlay = {},
            nowMillis = 0,
        )
    }),
    AppScreenTime({
        AppSheetPage(
            content = appContent().copy(screenTime = ScreenTimeInfo(minutesToday = 42, usageAccessGranted = true)),
            onEvent = {},
            onOverlay = {},
        )
    }),
    AppAddWidgetAndSuggestion({
        AppSheetPage(
            content = appContent().copy(
                publishesWidgets = true,
                isSuggestion = true,
                capabilities = SheetCapabilities(),
            ),
            onEvent = {},
            onOverlay = {},
        )
    }),
    AppScreenTimeNoAccess({
        AppSheetPage(
            content = appContent().copy(screenTime = ScreenTimeInfo(minutesToday = null, usageAccessGranted = false)),
            onEvent = {},
            onOverlay = {},
        )
    }),
    ScreenTimeRows({
        AppSheetOptionGroups(
            content = appContent().copy(screenTime = ScreenTimeInfo(minutesToday = null, usageAccessGranted = false)),
            offered = listOf(SheetAction.AddWidget, SheetAction.ChangeIcon, SheetAction.ScreenTime),
            ownPackageName = "",
            onEvent = {},
            onOverlay = {},
        )
    }),
    FolderMembers({
        FolderMemberBlock(members = folderMembers(), editing = false, onEvent = {}, onAddApps = {}, onDone = {})
    }),
    FolderEmpty({
        FolderMemberBlock(members = emptyList(), editing = false, onEvent = {}, onAddApps = {}, onDone = {})
    }),
    FolderEditing({
        FolderMemberBlock(members = folderMembers(), editing = true, onEvent = {}, onAddApps = {}, onDone = {})
    }),
    EditPage({
        EditPage(
            request = EditRequest(
                name = "Maps",
                placeholder = "Maps",
                iconLabel = "Maps",
                profile = ProfileKind.Work,
                profileLabel = "Work",
                hasCustomIcon = true,
            ),
            onEvent = {},
            onCancel = {},
        )
    }),
    HidePage({
        HidePage(current = Visibility.SearchOnly, onHide = {}, onCancel = {})
    }),
    FolderPicker({
        FolderPickerPage(
            folders = listOf(
                FolderSummary(id = "travel", name = "Travel", containsTarget = true),
                FolderSummary(id = "work", name = "Work", containsTarget = false),
            ),
            onMembership = { _, _ -> },
            onNewFolder = {},
            onCancel = {},
        )
    }),
    NewFolder({
        NewFolderPage(onCreate = {}, onCancel = {})
    }),
    AddApps({
        AddAppsPage(
            candidates = listOf(
                AppCandidate(id = "maps", name = "Maps", profile = ProfileKind.Personal, selected = true),
                AppCandidate(
                    id = "calendar",
                    name = "Calendar",
                    profile = ProfileKind.Work,
                    profileLabel = "Work",
                    selected = false,
                ),
            ),
            onMembership = { _, _ -> },
            onCancel = {},
        )
    }),
    IconPicker({
        IconPickerPage(
            model = IconPickerModel(
                selection = IconSelection.Symbol("home"),
                packs = listOf(
                    IconPickerModel.Pack("example.pack", "Sample icons", themed = false, drawableName = "inbox"),
                    IconPickerModel.Pack("example.themed", "Themed icons", themed = true, drawableName = "glyph"),
                ),
                monogram = "M",
            ),
            onChoose = {},
            onCancel = {},
            onAdjust = {},
        )
    }),
    AdjustIcon({
        AdjustIconPage(
            adjustment = IconConversion(invert = true, glyphScalePercent = 120),
            onAdjust = {},
            onCancel = {},
            icon = { LetterIcon(label = "Maps", profile = ProfileKind.Personal) },
        )
    }),
    CreateShortcut({
        CreateShortcutPage(
            creations = listOf(
                ShortcutCreation(id = "place", label = "Place"),
                ShortcutCreation(id = "share", label = "Share location"),
            ),
            onCreate = {},
            onCancel = {},
        )
    }),
    PopupContent({
        PopupContentPage(
            choice = PopupContentChoice(hidden = setOf(PopupContentBlock.Notifications)),
            onChoice = {},
            onCancel = {},
        )
    }),
}

private fun appContent(
    profile: ProfileKind = ProfileKind.Personal,
    profileLabel: String? = null,
    workPaused: Boolean = false,
    suspended: Boolean = false,
    suspendedReason: String? = null,
) = AppSheetContent(
    entryId = "maps",
    shownName = "Maps",
    systemLabel = "Maps",
    profile = profile,
    profileLabel = profileLabel,
    workPaused = workPaused,
    suspended = suspended,
    suspendedReason = suspendedReason,
    isFavourite = true,
    shortcuts = listOf(
        PopupShortcut(id = "navigate", shortLabel = "Navigate", longLabel = "Navigate home", rank = 0, manifest = true),
        PopupShortcut(id = "traffic", shortLabel = "Traffic", longLabel = "Show traffic", rank = 0, manifest = false),
    ),
    creations = listOf(ShortcutCreation(id = "place", label = "Place")),
    folders = listOf(FolderSummary(id = "travel", name = "Travel", containsTarget = false)),
    capabilities = SheetCapabilities(changeIcon = false),
)

private fun folderMembers() = listOf(
    FolderMember(
        id = "maps",
        name = "Maps",
        kind = FolderMember.Kind.App,
        profile = ProfileKind.Personal,
        preview = "Leave in 10 minutes",
    ),
    FolderMember(
        id = "navigate",
        name = "Navigate home",
        kind = FolderMember.Kind.Shortcut,
        profile = ProfileKind.Work,
        profileLabel = "Work",
        paused = true,
    ),
    FolderMember(
        id = "photos",
        name = "Photos",
        kind = FolderMember.Kind.App,
        profile = ProfileKind.Personal,
        suspended = true,
    ),
    FolderMember(
        id = "files",
        name = "Files",
        kind = FolderMember.Kind.App,
        profile = ProfileKind.Personal,
        archived = true,
    ),
    FolderMember(
        id = "notes",
        name = "Notes",
        kind = FolderMember.Kind.App,
        profile = ProfileKind.Personal,
        hidden = true,
    ),
    FolderMember(
        id = "calendar",
        name = "Calendar",
        kind = FolderMember.Kind.App,
        profile = ProfileKind.Personal,
    ),
)

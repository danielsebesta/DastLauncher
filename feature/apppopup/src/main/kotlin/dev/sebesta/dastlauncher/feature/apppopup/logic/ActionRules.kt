package dev.sebesta.dastlauncher.feature.apppopup.logic

import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.Visibility

internal fun SheetAction.isDestructive(): Boolean =
    this == SheetAction.Uninstall || this == SheetAction.DeleteFolder

internal fun AppSheetContent.actions(): List<SheetAction> {
    if (profile == ProfileKind.Private) return privateActions()
    return buildList {
        add(if (isFavourite) SheetAction.RemoveFavourite else SheetAction.Favourite)
        add(SheetAction.Folder)
        add(SheetAction.Edit)
        add(SheetAction.Hide)
        if (publishesWidgets && !workPaused) add(SheetAction.AddWidget)
        add(SheetAction.AppInfo)
        if (!isSystemApp) add(SheetAction.Uninstall)
    }
}

private fun AppSheetContent.privateActions(): List<SheetAction> = buildList {
    add(SheetAction.AppInfo)
    if (!isSystemApp) add(SheetAction.Uninstall)
}

internal fun shortcutActions(): List<SheetAction> = listOf(
    SheetAction.Rename,
    SheetAction.Folder,
    SheetAction.OpenApp,
    SheetAction.RemoveFromFavourites,
)

internal fun folderActions(): List<SheetAction> = listOf(
    SheetAction.Rename,
    SheetAction.EditMembers,
    SheetAction.DeleteFolder,
)

/** The two visibility levels the entry is not already at, in the spec's order. */
internal fun hideChoices(current: Visibility): List<Visibility> = listOf(
    Visibility.SearchOnly,
    Visibility.Never,
    Visibility.Shown,
).filter { it != current }

internal fun actionsPerRow(windowWidth: Dp): Int = if (windowWidth >= PopupMetrics.WideWindow) {
    PopupMetrics.WIDE_ACTION_COLUMNS
} else {
    PopupMetrics.COMPACT_ACTION_COLUMNS
}

/** At 200% font scale the action grid becomes a vertical list so labels are not cut. */
internal fun useActionList(fontScale: Float): Boolean = fontScale >= PopupMetrics.LARGE_FONT_SCALE

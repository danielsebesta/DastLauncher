package dev.sebesta.dastlauncher.feature.apppopup.logic

import androidx.compose.ui.unit.Dp
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.Visibility

internal fun SheetAction.isDestructive(): Boolean =
    this == SheetAction.Uninstall || this == SheetAction.DeleteFolder || this == SheetAction.RemoveFromList

internal fun AppSheetContent.isOwnEntry(ownPackageName: String): Boolean =
    packageName.isNotBlank() && packageName == ownPackageName

internal fun AppSheetContent.actions(ownPackageName: String): List<SheetAction> {
    if (profile == ProfileKind.Private) return privateActions()
    val isOwn = isOwnEntry(ownPackageName)
    return buildList {
        add(if (isFavourite) SheetAction.RemoveFavourite else SheetAction.Favourite)
        if (capabilities.folders) add(SheetAction.Folder)
        if (isFavourite) add(SheetAction.ReorderFavourites)
        if (!isOwn) {
            add(SheetAction.Edit)
            if (capabilities.changeIcon) add(SheetAction.ChangeIcon)
            add(SheetAction.Hide)
        }
        if (publishesWidgets && !workPaused) add(SheetAction.AddWidget)
        if (screenTime != null) add(SheetAction.ScreenTime)
        add(SheetAction.AppInfo)
        if (canUninstall && !isOwn) add(SheetAction.Uninstall)
    }
}

internal fun AppSheetContent.managementActions(ownPackageName: String): List<SheetAction> =
    actions(ownPackageName).filter { it.isManagement() }

private fun SheetAction.isManagement(): Boolean = when (this) {
    SheetAction.Favourite,
    SheetAction.RemoveFavourite,
    SheetAction.Folder,
    SheetAction.ReorderFavourites,
    SheetAction.Edit,
    SheetAction.Hide,
    -> true

    else -> false
}

private fun AppSheetContent.privateActions(): List<SheetAction> = buildList {
    add(SheetAction.AppInfo)
    if (canUninstall) add(SheetAction.Uninstall)
}

internal fun AppSheetContent.showsAppSwitches(ownPackageName: String): Boolean =
    profile != ProfileKind.Private && !isOwnEntry(ownPackageName)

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

internal fun useActionList(fontScale: Float): Boolean = fontScale >= PopupMetrics.LARGE_FONT_SCALE

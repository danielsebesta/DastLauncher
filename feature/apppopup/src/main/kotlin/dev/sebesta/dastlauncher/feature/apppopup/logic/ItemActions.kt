package dev.sebesta.dastlauncher.feature.apppopup.logic

import dev.sebesta.dastlauncher.feature.apppopup.ShortcutSheetContent

internal fun shortcutActions(content: ShortcutSheetContent): List<SheetAction> = buildList {
    add(SheetAction.Edit)
    add(SheetAction.Folder)
    if (content.canOpenOwnerSheet) add(SheetAction.OpenApp)
    if (content.originFolderId != null) add(SheetAction.RemoveFromFolder)
    add(if (content.isFavourite) SheetAction.RemoveFavourite else SheetAction.Favourite)
    if (content.isListed) add(SheetAction.RemoveFromList)
}

internal fun folderActions(canAddWidget: Boolean = false): List<SheetAction> = buildList {
    add(SheetAction.Rename)
    add(SheetAction.EditMembers)
    if (canAddWidget) add(SheetAction.AddWidget)
    add(SheetAction.DeleteFolder)
}

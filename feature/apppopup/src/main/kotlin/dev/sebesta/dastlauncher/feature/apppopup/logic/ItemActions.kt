package dev.sebesta.dastlauncher.feature.apppopup.logic

/** The actions a shortcut row in the sheet offers. */
internal fun shortcutActions(): List<SheetAction> = listOf(
    SheetAction.Rename,
    SheetAction.Folder,
    SheetAction.OpenApp,
    SheetAction.RemoveFromFavourites,
)

/** The actions a folder row in the sheet offers. [canAddWidget] adds the "Add widget" row (parity W8). */
internal fun folderActions(canAddWidget: Boolean = false): List<SheetAction> = buildList {
    add(SheetAction.Rename)
    add(SheetAction.EditMembers)
    if (canAddWidget) add(SheetAction.AddWidget)
    add(SheetAction.DeleteFolder)
}

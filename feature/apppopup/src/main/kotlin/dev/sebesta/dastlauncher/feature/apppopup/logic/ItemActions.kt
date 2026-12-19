package dev.sebesta.dastlauncher.feature.apppopup.logic

internal fun shortcutActions(): List<SheetAction> = listOf(
    SheetAction.Rename,
    SheetAction.Folder,
    SheetAction.OpenApp,
    SheetAction.RemoveFromFavourites,
)

internal fun folderActions(canAddWidget: Boolean = false): List<SheetAction> = buildList {
    add(SheetAction.Rename)
    add(SheetAction.EditMembers)
    if (canAddWidget) add(SheetAction.AddWidget)
    add(SheetAction.DeleteFolder)
}

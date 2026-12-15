package dev.sebesta.dastlauncher.feature.apppopup.logic

/** The actions a shortcut row in the sheet offers. */
internal fun shortcutActions(): List<SheetAction> = listOf(
    SheetAction.Rename,
    SheetAction.Folder,
    SheetAction.OpenApp,
    SheetAction.RemoveFromFavourites,
)

/** The actions a folder row in the sheet offers. */
internal fun folderActions(): List<SheetAction> = listOf(
    SheetAction.Rename,
    SheetAction.EditMembers,
    SheetAction.DeleteFolder,
)

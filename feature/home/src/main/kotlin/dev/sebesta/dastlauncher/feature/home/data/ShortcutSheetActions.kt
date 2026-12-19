package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.feature.home.HomeShortcut

internal sealed interface ShortcutSheetOrigin {
    data object Home : ShortcutSheetOrigin

    data class Folder(val folderId: Long) : ShortcutSheetOrigin
}

internal sealed interface ShortcutSheetAction {
    data object Rename : ShortcutSheetAction

    data object Folder : ShortcutSheetAction

    data object OpenOwnerSheet : ShortcutSheetAction

    data object AddToFavourites : ShortcutSheetAction

    data class RemoveFromFolder(val folderId: Long) : ShortcutSheetAction

    data object RemoveFromFavourites : ShortcutSheetAction

    data object RemoveFromList : ShortcutSheetAction
}

internal fun shortcutSheetActions(
    shortcut: HomeShortcut,
    isFavourite: Boolean,
    origin: ShortcutSheetOrigin,
): List<ShortcutSheetAction> = buildList {
    add(ShortcutSheetAction.Rename)
    add(ShortcutSheetAction.Folder)
    if (shortcut.ownerEntry != null) add(ShortcutSheetAction.OpenOwnerSheet)
    if (origin is ShortcutSheetOrigin.Folder) {
        add(ShortcutSheetAction.RemoveFromFolder(origin.folderId))
    }
    if (isFavourite) {
        add(ShortcutSheetAction.RemoveFromFavourites)
    } else {
        add(ShortcutSheetAction.AddToFavourites)
    }
    if (shortcut.isListed) add(ShortcutSheetAction.RemoveFromList)
}

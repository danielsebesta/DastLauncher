package dev.sebesta.dastlauncher.feature.apppopup.logic

import dev.sebesta.dastlauncher.feature.apppopup.PopupNotice

internal fun PopupNotice.offersUndo(): Boolean = when (this) {
    is PopupNotice.VisibilityChanged,
    PopupNotice.RemovedFromFavourites,
    PopupNotice.FolderDeleted,
    -> true

    is PopupNotice.Unavailable,
    is PopupNotice.Failed,
    is PopupNotice.ShortcutDisabled,
    PopupNotice.ActionFailed,
    PopupNotice.ReplyFailed,
    PopupNotice.PinFailed,
    -> false
}

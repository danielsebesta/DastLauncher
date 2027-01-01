package dev.sebesta.dastlauncher.feature.apppopup.logic

import dev.sebesta.dastlauncher.feature.apppopup.PopupNotice

internal fun PopupNotice.offersUndo(): Boolean = when (this) {
    is PopupNotice.VisibilityChanged,
    PopupNotice.RemovedFromFavourites,
    -> true

    is PopupNotice.Failed,
    is PopupNotice.ShortcutDisabled,
    PopupNotice.ActionFailed,
    PopupNotice.ReplyFailed,
    PopupNotice.PinFailed,
    -> false
}

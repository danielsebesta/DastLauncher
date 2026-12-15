package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

/** A snackbar the sheet shows after an action. The host sets it and clears it on [AppPopupEvent.DismissNotice]. */
@Immutable
sealed interface PopupNotice {
    /** The entry's visibility changed. Offers Undo. */
    data class VisibilityChanged(val visibility: Visibility) : PopupNotice

    /** A shortcut was unpinned. Offers Undo. */
    data object RemovedFromFavourites : PopupNotice

    /** The folder was deleted. Offers Undo. */
    data object FolderDeleted : PopupNotice

    /** The entry disappeared while its sheet was open. */
    data class Unavailable(val name: String) : PopupNotice

    /** An action could not start. [message] is the reason the host already has. */
    data class Failed(val message: String) : PopupNotice

    /** A pinned shortcut is disabled. [message] is the app's own text when it gave one. */
    data class ShortcutDisabled(val message: String?) : PopupNotice

    /** A typed reply could not be sent; the draft stays in the card's field for a retry. */
    data object ReplyFailed : PopupNotice

    /** A shortcut pin or unpin could not be written or reported to the system. */
    data object PinFailed : PopupNotice
}

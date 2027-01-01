package dev.sebesta.dastlauncher.feature.apppopup

import androidx.compose.runtime.Immutable

@Immutable
sealed interface PopupNotice {
    data class VisibilityChanged(val visibility: Visibility) : PopupNotice

    data object RemovedFromFavourites : PopupNotice

    data class Failed(val message: String) : PopupNotice

    data class ShortcutDisabled(val message: String?) : PopupNotice

    data object ActionFailed : PopupNotice

    data object ReplyFailed : PopupNotice

    data object PinFailed : PopupNotice
}

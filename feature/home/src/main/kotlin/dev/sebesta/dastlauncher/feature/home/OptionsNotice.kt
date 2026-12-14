package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.HiddenLevel

/** A note the app sheet shows in its snackbar after an action. */
sealed interface OptionsNotice {
    /** The entry moved from [previous] to [level]; Undo returns it. */
    data class VisibilityChanged(val level: HiddenLevel, val previous: HiddenLevel) : OptionsNotice

    /** An action could not start: the shortcut is gone, or the system refused the uninstall. */
    data object ActionFailed : OptionsNotice

    data object ReplyFailed : OptionsNotice
}

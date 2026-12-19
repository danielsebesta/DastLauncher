package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.HiddenLevel

sealed interface OptionsNotice {
    data class VisibilityChanged(val level: HiddenLevel, val previous: HiddenLevel) : OptionsNotice

    data object ActionFailed : OptionsNotice

    data object ReplyFailed : OptionsNotice

    data object PinFailed : OptionsNotice

    data object ShortcutUnpinned : OptionsNotice
}

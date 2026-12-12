package dev.sebesta.dastlauncher.feature.apppopup.logic

import dev.sebesta.dastlauncher.feature.apppopup.PopupShortcut
import dev.sebesta.dastlauncher.feature.apppopup.ShortcutCreation

internal sealed interface ShortcutSection {
    data object Hidden : ShortcutSection

    data object NeedsHome : ShortcutSection

    data class Listed(
        val shortcuts: List<PopupShortcut>,
        val creations: List<ShortcutCreation>,
        val canPin: Boolean,
    ) : ShortcutSection
}

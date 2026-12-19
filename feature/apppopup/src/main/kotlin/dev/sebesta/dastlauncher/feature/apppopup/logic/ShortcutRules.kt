package dev.sebesta.dastlauncher.feature.apppopup.logic

import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.feature.apppopup.AppSheetContent
import dev.sebesta.dastlauncher.feature.apppopup.PopupShortcut
import dev.sebesta.dastlauncher.feature.apppopup.ShortcutCreation

internal fun listedShortcuts(shortcuts: List<PopupShortcut>): List<PopupShortcut> {
    val enabled = shortcuts.filter { it.enabled }
    val manifest = enabled.filter { it.manifest }.sortedBy { it.rank }
    val dynamic = enabled.filterNot { it.manifest }.sortedBy { it.rank }
    return (manifest + dynamic).take(PopupMetrics.MAX_SHORTCUTS)
}

internal fun shortcutLabel(shortLabel: String, longLabel: String, longFitsOneLine: Boolean): String =
    if (longLabel.isNotBlank() && longFitsOneLine) longLabel else shortLabel

internal fun AppSheetContent.shortcutSection(): ShortcutSection {
    if (workPaused || suspended || archived) return ShortcutSection.Hidden
    if (!isHome) return ShortcutSection.NeedsHome
    val shown = listedShortcuts(shortcuts)
    val offered = if (profile == ProfileKind.Private) emptyList() else creations
    if (shown.isEmpty() && offered.isEmpty()) return ShortcutSection.Hidden
    return ShortcutSection.Listed(
        shortcuts = shown,
        creations = offered,
        canPin = profile != ProfileKind.Private && capabilities.pinShortcuts,
    )
}

package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.ResolvedShortcut
import dev.sebesta.dastlauncher.data.icons.resolve.PerAppIconChoice
import dev.sebesta.dastlauncher.data.library.CustomLabel
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.feature.home.HomeShortcut

internal fun AppIndex.homeShortcut(
    resolved: ResolvedShortcut,
    customLabels: Map<ShortcutKey, String>,
    listed: Set<ShortcutKey>,
    iconChoices: Map<AppEntryId, PerAppIconChoice> = emptyMap(),
): HomeShortcut? {
    if (resolved.state == ResolvedShortcut.State.OwnerMissing) return null
    return HomeShortcut(
        key = resolved.key,
        label = customLabels[resolved.key] ?: resolved.label,
        systemLabel = resolved.label,
        ownerLabel = resolved.ownerLabel,
        ownerEntry = ownerEntryOf(resolved),
        profileKind = resolved.profileKind,
        isListed = resolved.key in listed,
        state = resolved.state,
        isProfilePaused = profiles.firstOrNull { it.serial == resolved.profileSerial }?.isPaused == true,
        customIconEntryId = customIconId(resolved.key, iconChoices),
        isWebApp = resolved.isWebApp,
    )
}

private fun AppIndex.customIconId(
    key: ShortcutKey,
    iconChoices: Map<AppEntryId, PerAppIconChoice>,
): AppEntryId? {
    val id = key.iconChoiceId(profiles) ?: return null
    val choice = iconChoices[id] ?: return null
    return id.takeUnless { choice == PerAppIconChoice.Automatic }
}

internal fun AppIndex.homeShortcuts(
    resolved: Map<ShortcutKey, ResolvedShortcut>,
    customLabels: List<CustomLabel>,
    listed: Collection<ShortcutKey>,
    iconChoices: Map<AppEntryId, PerAppIconChoice> = emptyMap(),
): Map<ShortcutKey, HomeShortcut> {
    val labels = customLabels.mapNotNull { label ->
        (label.target as? LibraryTarget.Shortcut)?.key?.let { it to label.label }
    }.toMap()
    val listedKeys = listed.toSet()
    return resolved.values.mapNotNull { shortcut ->
        homeShortcut(shortcut, labels, listedKeys, iconChoices)?.let { shortcut.key to it }
    }.toMap()
}

private fun AppIndex.ownerEntryOf(resolved: ResolvedShortcut): AppEntry? {
    val serial = resolved.profileSerial ?: return null
    if (resolved.profileKind == ProfileKind.Private) return null
    val entries = entriesOf(resolved.key.packageName, serial)
    return entries.firstOrNull { it.id.activityName == resolved.activityName }
        ?: entries.singleOrNull()
        ?: entries.firstOrNull()
}

package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.ResolvedShortcut
import dev.sebesta.dastlauncher.data.library.CustomLabel
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.feature.home.HomeShortcut

/**
 * The home row for one stored shortcut, or null when it is a tombstone: its owning package is gone from
 * the profile, so it is kept in the store and drawn nowhere, like an uninstalled favourite app (app index
 * rules 13 and 14). Reinstalling the owner and the shortcut id returning brings the row back with its
 * place, its folder memberships and its custom label, because nothing was deleted.
 *
 * A disabled, missing or unavailable shortcut is not a tombstone: its row stays, dimmed, and a tap
 * explains (app-popup rules 16 and 50). Its shown name is the custom label when there is one, so the row
 * the user renamed keeps the name they know even while the system will not answer for it.
 */
internal fun AppIndex.homeShortcut(
    resolved: ResolvedShortcut,
    customLabels: Map<ShortcutKey, String>,
    listed: Set<ShortcutKey>,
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
    )
}

/** Every stored shortcut that has a row, by its stored key. Tombstones are absent, not null-valued. */
internal fun AppIndex.homeShortcuts(
    resolved: Map<ShortcutKey, ResolvedShortcut>,
    customLabels: List<CustomLabel>,
    listed: Collection<ShortcutKey>,
): Map<ShortcutKey, HomeShortcut> {
    val labels = customLabels.mapNotNull { label ->
        (label.target as? LibraryTarget.Shortcut)?.key?.let { it to label.label }
    }.toMap()
    val listedKeys = listed.toSet()
    return resolved.values.mapNotNull { shortcut ->
        homeShortcut(shortcut, labels, listedKeys)?.let { shortcut.key to it }
    }.toMap()
}

/**
 * The owning app's entry for "Open {app} sheet": the entry of the activity the system reports for the
 * shortcut when the index has it, else the package's only entry in that profile, else its first entry in
 * list order. Null when the package has no entry in the profile, and the action is then left out.
 */
private fun AppIndex.ownerEntryOf(resolved: ResolvedShortcut): AppEntry? {
    val serial = resolved.profileSerial ?: return null
    if (resolved.profileKind == ProfileKind.Private) return null
    val entries = entriesOf(resolved.key.packageName, serial)
    return entries.firstOrNull { it.id.activityName == resolved.activityName }
        ?: entries.singleOrNull()
        ?: entries.firstOrNull()
}

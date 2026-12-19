package dev.sebesta.dastlauncher.data.search.shortcuts

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.data.search.Availability
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchField
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.apps.toUsageKind
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.usage.UsageKey
import dev.sebesta.dastlauncher.data.usage.UsageKind

/**
 * A shortcut as a search entry: its short label is the title, its long label another readable text, and the app that
 * owns it the second line of the row. The id is the encoded [ShortcutId], which is what starts the shortcut.
 */
internal fun ShortcutRecord.toSearchEntry(app: AppEntry): SearchEntry? {
    val title = shortLabel?.takeIf { it.isNotBlank() } ?: longLabel?.takeIf { it.isNotBlank() } ?: return null
    val profile = app.profileKind.toUsageKind()
    return SearchEntry(
        source = SearchSource.Shortcuts,
        id = ShortcutId(app.id.profileSerial, app.id.packageName, id).toString(),
        title = title,
        fields = listOfNotNull(
            longLabel?.takeIf { it.isNotBlank() && it != title }?.let { SearchField(it, FieldRole.Other) },
        ),
        subtitle = app.label,
        usageKey = UsageKey(UsageKind.Shortcut, "${app.id.packageName}/$id", profile),
        profile = profile,
    )
}

/**
 * A listed shortcut (a PWA) as a search entry. It is the same row the pinned read above would give,
 * with the name the alphabetical list shows: the user's custom label first, then the shortcut's long
 * label, so renaming a PWA renames it in search too and the system labels still find it. The owner
 * app is the second line when the index has one; a listed shortcut whose owner has no entry left is
 * still found, because the registry, not the owner's row, is what lists it.
 */
internal fun ShortcutRecord.toListedSearchEntry(
    key: ShortcutKey,
    profileSerial: Long,
    profileKind: ProfileKind,
    ownerLabel: String?,
    customLabel: String?,
    isProfilePaused: Boolean,
): SearchEntry? {
    val systemTitle = longLabel?.takeIf { it.isNotBlank() } ?: shortLabel?.takeIf { it.isNotBlank() }
    val title = customLabel?.takeIf { it.isNotBlank() } ?: systemTitle ?: return null
    val profile = profileKind.toUsageKind()
    val otherLabels = listOfNotNull(shortLabel, longLabel)
        .filter { it.isNotBlank() && it != title }
        .distinct()
    return SearchEntry(
        source = SearchSource.Shortcuts,
        id = ShortcutId(profileSerial, key.packageName, id).toString(),
        title = title,
        fields = otherLabels.map { SearchField(it, FieldRole.Other) },
        subtitle = ownerLabel,
        usageKey = UsageKey(UsageKind.Shortcut, "${key.packageName}/$id", profile),
        profile = profile,
        availability = if (isProfilePaused) Availability.Paused else Availability.Available,
    )
}

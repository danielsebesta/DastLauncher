package dev.sebesta.dastlauncher.data.search.shortcuts

import dev.sebesta.dastlauncher.core.model.AppEntry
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

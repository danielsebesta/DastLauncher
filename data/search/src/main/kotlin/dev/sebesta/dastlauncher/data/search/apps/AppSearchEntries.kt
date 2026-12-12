package dev.sebesta.dastlauncher.data.search.apps

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.data.search.Availability
import dev.sebesta.dastlauncher.data.search.SearchEntry
import dev.sebesta.dastlauncher.data.search.SearchField
import dev.sebesta.dastlauncher.data.search.SearchSource
import dev.sebesta.dastlauncher.data.search.match.FieldRole
import dev.sebesta.dastlauncher.data.usage.UsageKey
import dev.sebesta.dastlauncher.data.usage.UsageKind
import dev.sebesta.dastlauncher.core.model.HiddenLevel as ModelHiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind as ModelProfileKind
import dev.sebesta.dastlauncher.data.search.HiddenLevel as SearchHiddenLevel
import dev.sebesta.dastlauncher.data.usage.ProfileKind as UsageProfileKind

/**
 * Every app that search may find: the index's entries, and the private space's while it is unlocked. A locked space
 * gives nothing, so its rows disappear the moment it locks (rules 62 and 63).
 */
fun AppIndex.searchableApps(): List<AppEntry> {
    val unlocked = privateSpace?.takeUnless { it.isLocked }?.entries.orEmpty()
    return entries + unlocked
}

/** The id of the [SearchEntry] of this app, so that a result row can be matched to its index entry. */
fun AppEntryId.toSearchId(): String = "$profileSerial/$packageName/$activityName"

/** Where this app's openings are counted, or null for a private app: nothing about those is recorded (rule 64). */
fun AppEntry.usageKey(): UsageKey? =
    if (profileKind == ModelProfileKind.Private) {
        null
    } else {
        UsageKey(UsageKind.App, "${id.packageName}/${id.activityName}", profileKind.toUsageKind())
    }

internal fun AppIndex.toSearchEntries(): List<SearchEntry> = searchableApps().map { it.toSearchEntry() }

private fun AppEntry.toSearchEntry() = SearchEntry(
    source = SearchSource.Apps,
    id = id.toSearchId(),
    title = label,
    fields = buildList {
        add(SearchField(id.packageName, FieldRole.Package))
        // A renamed app is still found by its system label (app index rule 29).
        if (systemLabel != label) add(SearchField(systemLabel, FieldRole.Other))
    },
    // Search only stays in search; never leaves it, so its entries are dropped before matching (rule 33).
    hidden = hiddenLevel.toSearchLevel(),
    usageKey = usageKey(),
    profile = profileKind.toUsageKind(),
    availability = when {
        isSuspended -> Availability.Suspended
        isProfilePaused -> Availability.Paused
        else -> Availability.Available
    },
)

/** Shortcut rows count in the same profiles, so they read this mapping too. */
internal fun ModelProfileKind.toUsageKind(): UsageProfileKind = when (this) {
    ModelProfileKind.Personal -> UsageProfileKind.Personal
    ModelProfileKind.Work, ModelProfileKind.Clone -> UsageProfileKind.Work
    ModelProfileKind.Private -> UsageProfileKind.Private
}

private fun ModelHiddenLevel.toSearchLevel(): SearchHiddenLevel = when (this) {
    ModelHiddenLevel.Shown -> SearchHiddenLevel.Everywhere
    ModelHiddenLevel.SearchOnly -> SearchHiddenLevel.SearchOnly
    ModelHiddenLevel.Never -> SearchHiddenLevel.Never
}

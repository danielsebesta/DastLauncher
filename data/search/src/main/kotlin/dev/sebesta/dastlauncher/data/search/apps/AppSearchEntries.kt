package dev.sebesta.dastlauncher.data.search.apps

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.isModeHidden
import dev.sebesta.dastlauncher.core.model.modeHiddenExtra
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

fun AppIndex.searchableApps(): List<AppEntry> {
    val unlocked = privateSpace?.takeUnless { it.isLocked }?.entries.orEmpty()
    return entries + unlocked
}

fun AppEntryId.toSearchId(): String = "$profileSerial/$packageName/$activityName"

fun AppEntry.usageKey(): UsageKey? =
    if (profileKind == ModelProfileKind.Private) {
        null
    } else {
        UsageKey(UsageKind.App, "${id.packageName}/${id.activityName}", profileKind.toUsageKind())
    }

internal fun AppIndex.toSearchEntries(
    mode: LauncherMode? = null,
    standings: AppStandings = AppStandings(),
): List<SearchEntry> {
    val apps = searchableApps()
    val extra = modeHiddenExtra(apps, mode)
    return apps.map { app ->
        if (app.isModeHidden(extra)) {
            app.copy(hiddenLevel = ModelHiddenLevel.Never).toSearchEntry(standings)
        } else {
            app.toSearchEntry(standings)
        }
    }
}

private fun AppEntry.toSearchEntry(standings: AppStandings) = SearchEntry(
    source = SearchSource.Apps,
    id = id.toSearchId(),
    title = label,
    fields = buildList {
        add(SearchField(id.packageName, FieldRole.Package))
        if (systemLabel != label) add(SearchField(systemLabel, FieldRole.Other))
    },
    hidden = hiddenLevel.toSearchLevel(),
    usageKey = usageKey(),
    profile = profileKind.toUsageKind(),
    availability = when {
        isSuspended -> Availability.Suspended
        isProfilePaused -> Availability.Paused
        else -> Availability.Available
    },
    launchScore = standings.launchScoreOf(this),
    isFavourite = standings.isFavourite(this),
)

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

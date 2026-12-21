package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.isModeHidden
import dev.sebesta.dastlauncher.core.model.modeHiddenExtra
import dev.sebesta.dastlauncher.data.search.apps.usageKey
import dev.sebesta.dastlauncher.data.usage.UsageStore
import dev.sebesta.dastlauncher.feature.search.model.SearchRow

private const val MAX_SUGGESTIONS = 8

internal class SuggestedApps(private val usage: UsageStore) {
    suspend fun from(
        index: AppIndex,
        mode: LauncherMode? = null,
        excluded: Set<AppEntryId> = emptySet(),
    ): List<SearchRow.App> {
        val snapshot = usage.snapshot()
        val extra = modeHiddenExtra(index.entries, mode)
        return index.entries
            .filter {
                it.hiddenLevel != HiddenLevel.Never && !it.isModeHidden(extra) &&
                    !it.isSuspended && !it.isProfilePaused && it.id !in excluded
            }
            .mapNotNull { app ->
                val key = app.usageKey() ?: return@mapNotNull null
                val lastUsed = snapshot.lastUsedMillis(key) ?: return@mapNotNull null
                Used(app, snapshot.level(key), lastUsed)
            }
            .sortedWith(compareByDescending<Used> { it.level }.thenByDescending { it.lastUsedMillis })
            .take(MAX_SUGGESTIONS)
            .map { it.app.toRow() }
    }

    private class Used(val app: AppEntry, val level: Int, val lastUsedMillis: Long)
}

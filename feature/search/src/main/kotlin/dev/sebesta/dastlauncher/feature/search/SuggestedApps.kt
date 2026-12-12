package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.data.search.apps.usageKey
import dev.sebesta.dastlauncher.data.usage.UsageStore
import dev.sebesta.dastlauncher.feature.search.model.SearchRow

private const val MAX_SUGGESTIONS = 8

/**
 * The apps shown for empty text (rule 8): apps opened before, the most used first and then the most recent. Apps that
 * cannot be opened now are left out, and so is every private app, which records no usage. An app hidden from search is
 * left out too, because no text may find it (app index rule 33); one hidden as search-only is suggested like any other.
 */
internal class SuggestedApps(private val usage: UsageStore) {
    suspend fun from(index: AppIndex): List<SearchRow.App> {
        val snapshot = usage.snapshot()
        return index.entries
            .filter { it.hiddenLevel != HiddenLevel.Never && !it.isSuspended && !it.isProfilePaused }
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

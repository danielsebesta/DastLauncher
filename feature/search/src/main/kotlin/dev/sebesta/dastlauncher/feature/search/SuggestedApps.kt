package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.isModeHidden
import dev.sebesta.dastlauncher.core.model.modeHiddenExtra
import dev.sebesta.dastlauncher.data.search.apps.usageKey
import dev.sebesta.dastlauncher.data.usage.UsageStore
import dev.sebesta.dastlauncher.feature.search.model.SearchRow

private const val MAX_SUGGESTIONS = 8

/**
 * The apps shown for empty text (rule 8): apps opened before, the most used first and then the most recent. Apps that
 * cannot be opened now are left out, and so is every private app, which records no usage. An app hidden from search is
 * left out too, because no text may find it (app index rule 33); one hidden as search-only is suggested like any other.
 * An app the active [mode] hides is left out as well: the empty-query list is a search surface, so a mode-hidden app
 * must not resurface here. Additive only, and a private app is never named or matched by a mode.
 */
internal class SuggestedApps(private val usage: UsageStore) {
    suspend fun from(index: AppIndex, mode: LauncherMode? = null): List<SearchRow.App> {
        val snapshot = usage.snapshot()
        val extra = modeHiddenExtra(index.entries, mode)
        return index.entries
            .filter {
                it.hiddenLevel != HiddenLevel.Never && !it.isModeHidden(extra) &&
                    !it.isSuspended && !it.isProfilePaused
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

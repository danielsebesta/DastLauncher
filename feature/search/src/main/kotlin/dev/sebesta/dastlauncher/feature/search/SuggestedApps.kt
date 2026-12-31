package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.search.apps.usageKey
import dev.sebesta.dastlauncher.data.usage.UsageStore

internal const val SUGGESTED_MAX = 5

internal class SuggestedApps(private val usage: UsageStore) {
    suspend fun from(offered: List<AppEntry>): List<AppEntry> {
        val snapshot = usage.snapshot()
        return offered
            .mapNotNull { app ->
                val key = app.usageKey() ?: return@mapNotNull null
                val lastUsed = snapshot.lastUsedMillis(key) ?: return@mapNotNull null
                Used(app, snapshot.level(key), lastUsed)
            }
            .sortedWith(compareByDescending<Used> { it.level }.thenByDescending { it.lastUsedMillis })
            .take(SUGGESTED_MAX)
            .map { it.app }
    }

    private class Used(val app: AppEntry, val level: Int, val lastUsedMillis: Long)
}

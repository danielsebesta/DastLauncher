package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.data.usage.UsageStore

internal class EmptySearchApps(usage: UsageStore) {
    private val installed = RecentlyInstalledApps()
    private val suggested = SuggestedApps(usage)

    suspend fun from(index: AppIndex, mode: LauncherMode?, activity: AppActivity?): SearchBody.Idle {
        if (activity == null) return SearchBody.Idle()
        val offered = index.offeredApps(mode)
        val opened = recentlyOpenedApps(offered, activity)
        val fresh = installed.from(offered, activity)
        val shown = (opened + fresh).mapTo(HashSet()) { it.id }
        val others = offered.filter { it.id !in shown && !activity.isFavourite(it) }
        return SearchBody.Idle(
            suggestions = suggested.from(others).rows(),
            recentlyInstalled = fresh.rows(),
            recentlyOpened = opened.rows(),
        )
    }

    private fun List<AppEntry>.rows() = map { it.toRow() }
}

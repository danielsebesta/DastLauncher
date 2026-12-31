package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.data.usage.UsageStore

internal class EmptySearchApps(usage: UsageStore) {
    private val installed = RecentlyInstalledApps()
    private val suggested = SuggestedApps(usage)

    suspend fun from(index: AppIndex, mode: LauncherMode?, activity: AppActivity?): SearchBody.Idle {
        val offered = index.offeredApps(mode)
        val opened = activity?.let { recentlyOpenedApps(offered, it) }.orEmpty()
        val fresh = activity?.let { installed.from(offered, it) }.orEmpty()
        val shown = (opened + fresh).mapTo(HashSet()) { it.id }
        val others = offered.filter { it.id !in shown && activity?.isFavourite(it) != true }
        return SearchBody.Idle(
            suggestions = suggested.from(others).rows(),
            recentlyInstalled = fresh.rows(),
            recentlyOpened = opened.rows(),
        )
    }

    private fun List<AppEntry>.rows() = map { it.toRow() }
}

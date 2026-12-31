package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.core.model.AppEntry

internal const val RECENTLY_OPENED_MAX = 5

internal fun recentlyOpenedApps(offered: List<AppEntry>, activity: AppActivity): List<AppEntry> =
    offered
        .mapNotNull { app -> activity.lastOpenedMillis(app)?.let { app to it } }
        .sortedByDescending { (_, openedMillis) -> openedMillis }
        .take(RECENTLY_OPENED_MAX)
        .map { (app, _) -> app }

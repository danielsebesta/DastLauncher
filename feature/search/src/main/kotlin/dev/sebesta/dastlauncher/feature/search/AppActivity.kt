package dev.sebesta.dastlauncher.feature.search

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.data.apps.launchHistoryKey
import dev.sebesta.dastlauncher.data.library.AppKey

internal data class AppActivity(
    private val openedMillis: Map<AppKey, Long> = emptyMap(),
    private val favourites: Set<AppKey> = emptySet(),
) {
    fun lastOpenedMillis(app: AppEntry): Long? = app.historyKey()?.let(openedMillis::get)

    fun isFavourite(app: AppEntry): Boolean = app.historyKey()?.let { it in favourites } == true

    private fun AppEntry.historyKey(): AppKey? = launchHistoryKey(id, profileKind)

    override fun toString(): String = "AppActivity(opened=${openedMillis.size}, favourites=${favourites.size})"
}

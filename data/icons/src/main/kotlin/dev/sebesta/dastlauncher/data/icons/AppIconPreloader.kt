package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.core.model.AppEntryId

/**
 * Preloads app icons into the memory and disk caches ahead of scroll and rail jumps so visible rows and the first
 * icons under each rail letter are already warm. Private Space icons are never prefetched.
 */
interface AppIconPreloader {
    /** Renders [ids] at [sizePx] into the caches on `Dispatchers.Default`. */
    suspend fun prefetch(ids: List<AppEntryId>, sizePx: Int)

    /** Schedules [prefetch] in the background without blocking the UI caller. */
    fun requestPrefetch(ids: List<AppEntryId>, sizePx: Int)

    object NoOp : AppIconPreloader {
        override suspend fun prefetch(ids: List<AppEntryId>, sizePx: Int) = Unit

        override fun requestPrefetch(ids: List<AppEntryId>, sizePx: Int) = Unit
    }
}

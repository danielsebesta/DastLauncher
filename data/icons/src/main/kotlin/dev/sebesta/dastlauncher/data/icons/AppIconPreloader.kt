package dev.sebesta.dastlauncher.data.icons

import dev.sebesta.dastlauncher.core.model.AppEntryId

interface AppIconPreloader {
    suspend fun prefetch(ids: List<AppEntryId>, sizePx: Int)

    fun requestPrefetch(ids: List<AppEntryId>, sizePx: Int)

    fun requestWarmup(ids: List<AppEntryId>, sizePx: Int)

    object NoOp : AppIconPreloader {
        override suspend fun prefetch(ids: List<AppEntryId>, sizePx: Int) = Unit

        override fun requestPrefetch(ids: List<AppEntryId>, sizePx: Int) = Unit

        override fun requestWarmup(ids: List<AppEntryId>, sizePx: Int) = Unit
    }
}

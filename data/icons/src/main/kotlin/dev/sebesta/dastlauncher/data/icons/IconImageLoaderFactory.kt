package dev.sebesta.dastlauncher.data.icons

import android.content.Context
import coil3.ImageLoader
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import coil3.request.CachePolicy
import coil3.request.crossfade
import coil3.serviceLoaderEnabled
import kotlinx.coroutines.CoroutineDispatcher

/**
 * An image loader that knows only [dev.sebesta.dastlauncher.core.model.AppEntryId]. Icons stay in a size-bounded
 * memory cache; there is no disk cache, so nothing about an app, a private one above all, is written out.
 */
internal fun createIconImageLoader(
    context: Context,
    pipeline: IconPipeline,
    platform: IconPlatform,
    dispatcher: CoroutineDispatcher,
): ImageLoader = ImageLoader.Builder(context)
    .components {
        add(AppEntryIdKeyer(platform.defaultSizePx))
        add(AppIconFetcher.Factory(pipeline, platform.defaultSizePx))
    }
    .serviceLoaderEnabled(false)
    .memoryCache {
        MemoryCache.Builder()
            .maxSizeBytes(iconMemoryCacheBytes(platform.memoryClassMb, platform.defaultSizePx))
            .build()
    }
    .diskCache(null as DiskCache?)
    .diskCachePolicy(CachePolicy.DISABLED)
    .fetcherCoroutineContext(dispatcher)
    .crossfade(false)
    .build()

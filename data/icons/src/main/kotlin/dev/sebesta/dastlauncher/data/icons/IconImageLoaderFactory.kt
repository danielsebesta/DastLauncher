package dev.sebesta.dastlauncher.data.icons

import android.content.Context
import coil3.ImageLoader
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import coil3.request.CachePolicy
import coil3.request.crossfade
import coil3.serviceLoaderEnabled
import kotlinx.coroutines.CoroutineDispatcher

internal fun createIconImageLoader(
    context: Context,
    pipeline: IconPipeline,
    platform: IconPlatform,
    dispatcher: CoroutineDispatcher,
    diskCache: IconDiskCache? = null,
): ImageLoader = ImageLoader.Builder(context)
    .components {
        add(AppEntryIdKeyer(platform.defaultSizePx))
        add(AppIconFetcher.Factory(pipeline, platform.defaultSizePx, diskCache))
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

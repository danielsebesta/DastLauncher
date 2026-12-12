package dev.sebesta.dastlauncher.data.icons

import android.app.ActivityManager
import android.content.Context
import coil3.ImageLoader
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import coil3.request.CachePolicy
import coil3.request.crossfade
import coil3.serviceLoaderEnabled
import kotlinx.coroutines.CoroutineDispatcher

private const val BYTES_PER_MEGABYTE = 1024L * 1024L
private const val MEMORY_CLASS_SHARE = 8L
private const val MIN_MEMORY_CACHE_BYTES = 8L * BYTES_PER_MEGABYTE
private const val MAX_MEMORY_CACHE_BYTES = 32L * BYTES_PER_MEGABYTE

/**
 * The one loader for pictures that are not app icons: sender avatars, message images, album art and contact photos.
 *
 * Nothing it loads is written anywhere (notifications spec rule 35, search spec rule 72): the loader has no disk cache
 * and its disk policy is disabled, so the pictures of a notification, a session or a contact stay in memory and go with
 * the process. The memory cache is bounded, so a long list of avatars cannot grow the launcher's heap.
 */
fun createSharedImageLoader(context: Context, dispatcher: CoroutineDispatcher): ImageLoader {
    val activityManager = context.getSystemService(ActivityManager::class.java)
    val memoryCacheBytes = sharedImageCacheBytes(activityManager.memoryClass)
    return ImageLoader.Builder(context)
        .serviceLoaderEnabled(false)
        .memoryCache { MemoryCache.Builder().maxSizeBytes(memoryCacheBytes).build() }
        .diskCache(null as DiskCache?)
        .diskCachePolicy(CachePolicy.DISABLED)
        .fetcherCoroutineContext(dispatcher)
        .crossfade(false)
        .build()
}

internal fun sharedImageCacheBytes(memoryClassMb: Int): Long =
    (memoryClassMb.toLong() * BYTES_PER_MEGABYTE / MEMORY_CLASS_SHARE)
        .coerceIn(MIN_MEMORY_CACHE_BYTES, MAX_MEMORY_CACHE_BYTES)

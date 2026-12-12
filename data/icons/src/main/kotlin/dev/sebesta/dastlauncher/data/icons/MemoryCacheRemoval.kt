package dev.sebesta.dastlauncher.data.icons

import coil3.ImageLoader

internal fun ImageLoader.removeFromMemoryCache(matches: (String) -> Boolean) {
    val cache = memoryCache ?: return
    cache.keys.filter { matches(it.key) }.forEach(cache::remove)
}

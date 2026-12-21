package dev.sebesta.dastlauncher.data.icons

import android.graphics.Bitmap
import coil3.memory.MemoryCache
import java.util.concurrent.ConcurrentHashMap

internal class FirstScreenIcons {
    private val icons = ConcurrentHashMap<MemoryCache.Key, Bitmap>()

    operator fun get(key: MemoryCache.Key): Bitmap? = icons[key]

    val size: Int get() = icons.size

    fun replaceWith(kept: Map<MemoryCache.Key, Bitmap>) {
        icons.keys.retainAll(kept.keys)
        icons.putAll(kept)
    }

    fun forget(matches: (String) -> Boolean) {
        icons.keys.removeIf { matches(it.key) }
    }

    fun clear() = icons.clear()
}

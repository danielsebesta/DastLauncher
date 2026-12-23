package dev.sebesta.dastlauncher.data.notifications

import android.content.ComponentCallbacks2
import android.graphics.Bitmap
import android.util.LruCache
import dev.sebesta.dastlauncher.core.model.NotificationPicture
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class NotificationPictureCache(maxBytes: Int) {
    @Inject
    constructor() : this(MAX_BYTES)

    private data class Entry(val picture: NotificationPicture, val sizePx: Int)

    private val lock = Any()
    private var liveKeys: Set<String> = emptySet()
    private val bitmaps = object : LruCache<Entry, Bitmap>(maxBytes) {
        override fun sizeOf(key: Entry, value: Bitmap): Int = value.allocationByteCount
    }

    fun get(picture: NotificationPicture, sizePx: Int): Bitmap? = bitmaps.get(Entry(picture, sizePx))

    fun put(picture: NotificationPicture, sizePx: Int, bitmap: Bitmap) = synchronized(lock) {
        if (picture.notificationKey in liveKeys) bitmaps.put(Entry(picture, sizePx), bitmap)
        Unit
    }

    fun retain(notificationKeys: Set<String>) = synchronized(lock) {
        liveKeys = notificationKeys
        bitmaps.snapshot().keys
            .filterNot { it.picture.notificationKey in notificationKeys }
            .forEach { bitmaps.remove(it) }
    }

    fun trimMemory(level: Int) = synchronized(lock) {
        when {
            level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND -> bitmaps.evictAll()
            level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN -> bitmaps.trimToSize(bitmaps.maxSize() / 2)
        }
    }

    private companion object {
        const val MAX_BYTES = 4 * 1024 * 1024
    }
}

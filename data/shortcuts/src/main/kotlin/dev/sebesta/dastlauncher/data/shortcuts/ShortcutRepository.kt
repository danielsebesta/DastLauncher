package dev.sebesta.dastlauncher.data.shortcuts

import android.graphics.Bitmap
import android.graphics.drawable.Drawable
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId

interface ShortcutRepository {
    fun isHost(): Boolean

    fun cached(app: AppEntry): List<AppShortcut>?

    suspend fun load(app: AppEntry): List<AppShortcut>

    suspend fun icon(app: AppEntry, shortcutId: String, sizePx: Int): Bitmap?

    suspend fun symbol(app: AppEntry, shortcutId: String): Drawable?

    fun start(app: AppEntryId, shortcutId: String): Boolean

    fun canPin(app: AppEntryId, shortcutId: String): Boolean

    fun reportPinnedSet(app: AppEntryId, shortcutIds: List<String>)
}

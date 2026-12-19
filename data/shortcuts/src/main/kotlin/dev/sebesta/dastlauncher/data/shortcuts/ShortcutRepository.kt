package dev.sebesta.dastlauncher.data.shortcuts

import android.graphics.Bitmap
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId

interface ShortcutRepository {
    fun isHost(): Boolean

    fun cached(app: AppEntry): List<AppShortcut>?

    suspend fun load(app: AppEntry): List<AppShortcut>

    suspend fun icon(app: AppEntry, shortcutId: String, sizePx: Int): Bitmap?

    fun start(app: AppEntryId, shortcutId: String): Boolean

    fun requestPin(app: AppEntryId, shortcutId: String): PinRequestResult

    fun reportPinnedSet(app: AppEntryId, shortcutIds: List<String>)
}

package dev.sebesta.dastlauncher.data.shortcuts

import android.graphics.Bitmap
import dev.sebesta.dastlauncher.core.model.AppEntryId

internal interface ShortcutPlatform {
    fun isHost(): Boolean

    fun query(app: AppEntryId): List<AppShortcut>

    fun start(app: AppEntryId, shortcutId: String): Boolean

    fun canPin(app: AppEntryId, shortcutId: String): Boolean

    fun reportPinnedSet(app: AppEntryId, shortcutIds: List<String>)

    fun icon(app: AppEntryId, shortcutId: String, sizePx: Int): Bitmap?

    fun onShortcutsChanged(listener: (packageName: String) -> Unit)
}

package dev.sebesta.dastlauncher.data.shortcuts

import android.graphics.Bitmap
import dev.sebesta.dastlauncher.core.model.AppEntryId

/** The calls [ShortcutRepository] makes into the system, so the caching rules can be tested without it. */
internal interface ShortcutPlatform {
    fun isHost(): Boolean

    /** Empty when the profile is locked, the app is gone or the platform refuses. */
    fun query(app: AppEntryId): List<AppShortcut>

    fun start(app: AppEntryId, shortcutId: String): Boolean

    /** Asks the system to pin [shortcutId] of [app] (a ShortcutManager pin request). */
    fun requestPin(app: AppEntryId, shortcutId: String): PinRequestResult

    /** Replaces the launcher's whole pinned set for [app]'s package and profile. */
    fun reportPinnedSet(app: AppEntryId, shortcutIds: List<String>)

    /** The shortcut's unbadged icon as a circle [sizePx] wide; null when it has none or cannot be read now. */
    fun icon(app: AppEntryId, shortcutId: String, sizePx: Int): Bitmap?

    /** [listener] gets the package name whenever the system says that app's shortcuts changed. */
    fun onShortcutsChanged(listener: (packageName: String) -> Unit)
}

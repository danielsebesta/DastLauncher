package dev.sebesta.dastlauncher.data.shortcuts

import android.graphics.Bitmap
import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId

/**
 * Shortcuts of installed apps, read through the platform's launcher API.
 *
 * Every call needs the home role; without it nothing is read and no platform call is made. Shortcuts are kept in
 * memory and dropped when the system reports that an app's shortcuts changed. Nothing is written to disk, and
 * entries of a Private Space app are never kept at all.
 */
interface ShortcutRepository {
    /** True while DastLauncher holds the shortcut host permission, which comes with the home role. */
    fun isHost(): Boolean

    /** What is already in memory for [app], or null when a read is needed. Never blocks. */
    fun cached(app: AppEntry): List<AppShortcut>?

    /** All manifest, dynamic and pinned shortcuts of [app], in the app's own order. Empty when not host. */
    suspend fun load(app: AppEntry): List<AppShortcut>

    /**
     * The shortcut's own icon, without a profile badge, drawn as a circle [sizePx] wide: a contact's photo for a
     * conversation shortcut. Null when it has none, when not host, or when its profile is locked. Read off the main
     * thread and kept in memory only, except for a Private Space app, whose icons are not kept at all.
     */
    suspend fun icon(app: AppEntry, shortcutId: String, sizePx: Int): Bitmap?

    /** Starts the shortcut in the profile of [app]. False when it is gone, disabled or its profile is locked. */
    fun start(app: AppEntryId, shortcutId: String): Boolean
}

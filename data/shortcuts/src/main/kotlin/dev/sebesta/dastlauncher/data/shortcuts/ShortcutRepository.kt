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

    /**
     * Asks the system to pin [shortcutId] of [app] to the home screen, the platform call behind the sheet's
     * "Add to favourites" on a shortcut row (app-popup rules 14 and 51). As the home app the system pins the
     * shortcut when the request is accepted. Without the home role this is [PinRequestResult.NotHost] and no
     * platform call is made. A successful request drops the cached list, so the next read sees the shortcut
     * as pinned.
     */
    fun requestPin(app: AppEntryId, shortcutId: String): PinRequestResult

    /**
     * Tells the system the complete set of this launcher's pinned shortcuts for [app]'s package and profile
     * (app-popup rule 51): the platform call replaces the whole set, so the host passes every pinned id, not a
     * delta. The cached list is dropped, so the next read reflects the new set.
     */
    fun reportPinnedSet(app: AppEntryId, shortcutIds: List<String>)
}

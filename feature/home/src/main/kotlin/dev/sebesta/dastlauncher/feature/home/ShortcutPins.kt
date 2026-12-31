package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.data.library.ShortcutSnapshot
import dev.sebesta.dastlauncher.data.shortcuts.ShortcutRepository
import dev.sebesta.dastlauncher.feature.home.data.HomeLibrarySource
import dev.sebesta.dastlauncher.feature.home.data.shortcutTarget
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject

internal class ShortcutPins @Inject constructor(
    private val library: HomeLibrarySource,
    private val shortcuts: ShortcutRepository,
) {
    private val writes = Mutex()
    private var removed: RemovedShortcut? = null

    suspend fun setStarred(app: AppEntry, shortcutId: String, starred: Boolean): Set<String>? = writes.withLock {
        settleRemoval()
        val before = library.starredShortcutIds(app)
        when {
            app.profileKind == ProfileKind.Private -> null
            shortcutId in before == starred -> before
            starred -> star(app, shortcutId)
            else -> unstar(app, shortcutId)
        }
    }

    suspend fun undoRemoval(): Set<String>? = writes.withLock {
        val taken = removed ?: return null
        removed = null
        val restored = library.restoreShortcut(taken.snapshot)
        report(taken.app)
        if (restored) library.starredShortcutIds(taken.app) else null
    }

    suspend fun settle() = writes.withLock { settleRemoval() }

    suspend fun starredIds(app: AppEntry): Set<String> = library.starredShortcutIds(app)

    private suspend fun star(app: AppEntry, shortcutId: String): Set<String>? {
        if (!shortcuts.canPin(app.id, shortcutId) || !library.addShortcutFavourite(app, shortcutId)) return null
        report(app)
        return library.starredShortcutIds(app)
    }

    private suspend fun unstar(app: AppEntry, shortcutId: String): Set<String>? {
        val snapshot = app.shortcutTarget(shortcutId)?.let { library.snapshotShortcut(it.key) }
        if (!library.removeShortcutFavourite(app, shortcutId)) return null
        removed = snapshot?.let { RemovedShortcut(app, it) }
        if (removed == null) report(app)
        return library.starredShortcutIds(app)
    }

    private suspend fun settleRemoval() {
        val taken = removed ?: return
        removed = null
        report(taken.app)
    }

    private suspend fun report(app: AppEntry) =
        shortcuts.reportPinnedSet(app.id, library.pinnedShortcutIds(app).toList())

    suspend fun reportPinnedSet(key: ShortcutKey, profileKind: ProfileKind, profiles: List<AppProfile>) {
        if (profileKind == ProfileKind.Private) return
        val serial = profiles.firstOrNull { it.kind == profileKind }?.serial ?: return
        val reported = library.pinnedShortcutIds(key)
        shortcuts.reportPinnedSet(AppEntryId(key.packageName, "", serial), reported.toList())
    }

    private class RemovedShortcut(val app: AppEntry, val snapshot: ShortcutSnapshot)
}

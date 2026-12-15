package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.shortcuts.PinRequestResult
import dev.sebesta.dastlauncher.data.shortcuts.ShortcutRepository
import dev.sebesta.dastlauncher.feature.home.data.HomeLibrarySource
import javax.inject.Inject

/**
 * Pinning a shortcut to favourites, shared by the App sheet and the Row popup (app-popup rules 14 and 51).
 *
 * A pin asks the system first ([ShortcutRepository.requestPin]); only an accepted request writes the favourite
 * row. Both directions then report the complete pinned set of the package to the platform — the call replaces
 * the whole set, so it is the stored ids plus or minus this shortcut, never a delta.
 */
internal class ShortcutPins @Inject constructor(
    private val library: HomeLibrarySource,
    private val shortcuts: ShortcutRepository,
) {
    /**
     * Pins or unpins [shortcutId] of [app]. Returns the complete pinned set that was reported to the system, or
     * null when the pin was refused, the write failed, or [app] is a Private Space entry.
     */
    suspend fun setPinned(app: AppEntry, shortcutId: String, pinned: Boolean): Set<String>? {
        if (app.profileKind == ProfileKind.Private) return null
        val before = library.pinnedShortcutIds(app)
        val reported = if (pinned) {
            if (shortcuts.requestPin(app.id, shortcutId) != PinRequestResult.Requested) return null
            if (!library.addShortcutFavourite(app, shortcutId)) return null
            before + shortcutId
        } else {
            if (!library.removeShortcutFavourite(app, shortcutId)) return null
            before - shortcutId
        }
        shortcuts.reportPinnedSet(app.id, reported.toList())
        return reported
    }

    /** The shortcut ids of [app]'s package pinned in favourites or a folder — the set the pin buttons draw from. */
    suspend fun pinnedIds(app: AppEntry): Set<String> = library.pinnedShortcutIds(app)
}

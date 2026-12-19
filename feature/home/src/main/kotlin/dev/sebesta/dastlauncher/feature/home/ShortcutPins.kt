package dev.sebesta.dastlauncher.feature.home

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.library.ShortcutKey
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
        val written = if (pinned) pin(app, shortcutId) else library.removeShortcutFavourite(app, shortcutId)
        if (!written) return null
        // The complete set as stored after the write, never the set before plus or minus this id: a
        // listed shortcut unpinned from favourites stays in the alphabetical list, so it stays in the
        // report too, and reporting it away would unpin it on the platform (rules 14, 28 and 51).
        val reported = library.pinnedShortcutIds(app)
        shortcuts.reportPinnedSet(app.id, reported.toList())
        return reported
    }

    /** Asks the platform to pin, then stores the favourite row. False when either step refused. */
    private suspend fun pin(app: AppEntry, shortcutId: String): Boolean =
        shortcuts.requestPin(app.id, shortcutId) == PinRequestResult.Requested &&
            library.addShortcutFavourite(app, shortcutId)

    /**
     * Reports the complete pinned set of [key]'s package and profile after a Shortcut sheet write
     * (remove from favourites or list, folder membership, Undo). The owning entry may be gone, so the
     * profile is found in [profiles] by the shortcut's resolved [profileKind]; the platform report is
     * keyed by package and profile, and the activity in the id it takes is not read.
     */
    suspend fun reportPinnedSet(key: ShortcutKey, profileKind: ProfileKind, profiles: List<AppProfile>) {
        if (profileKind == ProfileKind.Private) return
        val serial = profiles.firstOrNull { it.kind == profileKind }?.serial ?: return
        val reported = library.pinnedShortcutIds(key)
        shortcuts.reportPinnedSet(AppEntryId(key.packageName, "", serial), reported.toList())
    }

    /** The shortcut ids of [app]'s package pinned in favourites or a folder — the set the pin buttons draw from. */
    suspend fun pinnedIds(app: AppEntry): Set<String> = library.pinnedShortcutIds(app)
}

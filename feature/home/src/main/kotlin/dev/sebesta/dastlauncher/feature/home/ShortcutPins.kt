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

internal class ShortcutPins @Inject constructor(
    private val library: HomeLibrarySource,
    private val shortcuts: ShortcutRepository,
) {
    suspend fun setPinned(app: AppEntry, shortcutId: String, pinned: Boolean): Set<String>? {
        if (app.profileKind == ProfileKind.Private) return null
        val written = if (pinned) pin(app, shortcutId) else library.removeShortcutFavourite(app, shortcutId)
        if (!written) return null
        val reported = library.pinnedShortcutIds(app)
        shortcuts.reportPinnedSet(app.id, reported.toList())
        return reported
    }

    private suspend fun pin(app: AppEntry, shortcutId: String): Boolean =
        shortcuts.requestPin(app.id, shortcutId) == PinRequestResult.Requested &&
            library.addShortcutFavourite(app, shortcutId)

    suspend fun reportPinnedSet(key: ShortcutKey, profileKind: ProfileKind, profiles: List<AppProfile>) {
        if (profileKind == ProfileKind.Private) return
        val serial = profiles.firstOrNull { it.kind == profileKind }?.serial ?: return
        val reported = library.pinnedShortcutIds(key)
        shortcuts.reportPinnedSet(AppEntryId(key.packageName, "", serial), reported.toList())
    }

    suspend fun pinnedIds(app: AppEntry): Set<String> = library.pinnedShortcutIds(app)
}

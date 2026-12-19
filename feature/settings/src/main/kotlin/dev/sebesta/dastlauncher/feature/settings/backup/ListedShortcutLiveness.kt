package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.data.apps.ResolvedShortcut
import dev.sebesta.dastlauncher.data.apps.ShortcutResolver
import dev.sebesta.dastlauncher.data.backup.BackupDocument
import dev.sebesta.dastlauncher.data.backup.ShortcutReference
import dev.sebesta.dastlauncher.data.library.ShortcutKey
import dev.sebesta.dastlauncher.data.backup.ProfileKind as BackupProfileKind
import dev.sebesta.dastlauncher.data.library.ProfileKind as LibraryProfileKind

/**
 * Which of [document]'s listed shortcuts this phone still publishes, for the import plan's pruning:
 * a PWA the browser no longer offers is skipped and reported instead of restored as a dead row.
 *
 * Null when the question could not be answered for every record — no listed section, no home role,
 * or a locked profile. The planner prunes nothing on shortcut grounds then: not knowing must not
 * delete a registry. A disabled shortcut is live; it exists, and its row explains itself on tap.
 */
internal suspend fun liveListedShortcuts(
    document: BackupDocument,
    resolver: ShortcutResolver,
    profiles: List<AppProfile>,
): Set<ShortcutReference>? {
    val records = document.layout.listedShortcuts ?: return null
    val keys = records.map { record ->
        ShortcutKey(
            packageName = record.packageName,
            shortcutId = record.shortcutId,
            profile = when (record.profileKind) {
                BackupProfileKind.PERSONAL -> LibraryProfileKind.Personal
                BackupProfileKind.WORK -> LibraryProfileKind.Work
            },
        )
    }
    val resolved = resolver.resolve(keys, profiles)
    val unanswered = keys.any { resolved[it]?.state == ResolvedShortcut.State.Unavailable }
    return if (unanswered) {
        null
    } else {
        records.zip(keys).filter { (_, key) ->
            val state = resolved[key]?.state
            state == ResolvedShortcut.State.Ready || state is ResolvedShortcut.State.Disabled
        }.map { (record, _) ->
            ShortcutReference(record.packageName, record.shortcutId, record.profileKind)
        }.toSet()
    }
}

package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.DeviceSnapshot
import dev.sebesta.dastlauncher.data.backup.ListedShortcut
import dev.sebesta.dastlauncher.data.backup.ProfileKind
import dev.sebesta.dastlauncher.data.backup.SkipReason
import dev.sebesta.dastlauncher.data.backup.reference

/**
 * Whether a listed shortcut survives the restore. A dead one is pruned and reported, never restored
 * as a row that can only explain itself: no work profile, the owning app gone (a browser uninstalled),
 * or the app no longer publishing this id (the PWA removed). The id is only judged when the device
 * could be asked ([DeviceSnapshot.liveShortcuts] non-null); not knowing keeps the record, and the row
 * stays dimmed until the shortcut returns or the user removes it from the list.
 */
internal fun keepListed(
    listed: ListedShortcut,
    device: DeviceSnapshot,
    index: InstalledIndex,
    draft: ImportDraft,
): Boolean {
    val live = device.liveShortcuts
    val reason = when {
        listed.profileKind == ProfileKind.WORK && !device.workProfilePresent ->
            SkipReason.MISSING_WORK_PROFILE

        !index.hasPackage(listed.packageName, listed.profileKind) -> SkipReason.MISSING_APP

        live != null && listed.reference() !in live -> SkipReason.MISSING_SHORTCUT

        else -> null
    }
    if (reason != null) draft.skip(BackupSection.LISTED_SHORTCUTS, reason, listed.packageName)
    return reason == null
}

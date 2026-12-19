package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.DeviceSnapshot
import dev.sebesta.dastlauncher.data.backup.ListedShortcut
import dev.sebesta.dastlauncher.data.backup.ProfileKind
import dev.sebesta.dastlauncher.data.backup.SkipReason
import dev.sebesta.dastlauncher.data.backup.reference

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

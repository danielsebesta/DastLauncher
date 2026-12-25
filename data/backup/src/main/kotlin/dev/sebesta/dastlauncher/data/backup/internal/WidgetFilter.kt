package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.DeviceSnapshot
import dev.sebesta.dastlauncher.data.backup.ProfileKind
import dev.sebesta.dastlauncher.data.backup.SkipReason
import dev.sebesta.dastlauncher.data.backup.WidgetPlacement

internal fun keepWidget(widget: WidgetPlacement, device: DeviceSnapshot, draft: ImportDraft): Boolean {
    val profileMissing = widget.profileKind == ProfileKind.WORK && !device.workProfilePresent
    if (profileMissing) draft.skip(BackupSection.WIDGETS, SkipReason.MISSING_WORK_PROFILE, widget.providerPackage)
    return !profileMissing
}

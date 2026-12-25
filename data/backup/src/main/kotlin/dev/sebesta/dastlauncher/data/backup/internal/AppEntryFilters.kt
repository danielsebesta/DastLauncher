package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.AppListEntry
import dev.sebesta.dastlauncher.data.backup.BackupSection
import dev.sebesta.dastlauncher.data.backup.DeviceSnapshot

internal fun keptAppEntries(
    entries: List<String>,
    device: DeviceSnapshot,
    index: InstalledIndex,
    draft: ImportDraft,
): List<String> = entries.mapNotNull(AppListEntry::read)
    .filter { app -> keepApp(app, BackupSection.SETTINGS, device, index, draft, packageOnly = false) }
    .map(AppListEntry::write)

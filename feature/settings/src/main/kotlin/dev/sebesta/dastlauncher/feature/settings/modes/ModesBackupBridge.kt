package dev.sebesta.dastlauncher.feature.settings.modes

import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.LauncherModeStorage
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.ModeEntryList
import dev.sebesta.dastlauncher.core.model.ModeEntryRecord
import dev.sebesta.dastlauncher.core.model.ModeRecord
import dev.sebesta.dastlauncher.core.model.StoredModes
import dev.sebesta.dastlauncher.data.backup.AppReference
import dev.sebesta.dastlauncher.data.backup.BackupMode
import dev.sebesta.dastlauncher.data.backup.ProfileKind as BackupProfileKind

/*
 * Modes across the backup boundary. Export goes through the storage codec
 * with forBackup = true, so sanitising, caps, Private Space dropping and
 * wallpaper/NFC stripping happen in the one tested place; BackupMode has
 * no field that could carry either reference back. Import rebuilds codec
 * records and unflattens, so a foreign file gets exactly the same
 * fail-closed treatment as a damaged store. The manual pin is never
 * exported and never imported: a restored phone starts automatic.
 */

/** What an import did, for the restore report. Counts only, never names or packages. */
data class ModesImportReport(
    val modesImported: Int,
    /** Entries kept although the app is not installed yet; they may install later. */
    val entriesKeptForMissingApps: Int,
)

object ModesBackupBridge {
    fun exportModes(modes: List<LauncherMode>): List<BackupMode> {
        val stored = LauncherModeStorage.flatten(modes, manualModeId = null, forBackup = true)
        return stored.modes.map { record ->
            BackupMode(
                id = record.id,
                name = record.name,
                favourites = stored.entries.refsFor(record.id, ModeEntryList.Favourites),
                hidden = stored.entries.refsFor(record.id, ModeEntryList.Hidden),
                scheduleDays = record.scheduleDays?.split(",")?.mapNotNull { it.trim().toIntOrNull() },
                scheduleStartMinute = record.scheduleStartMinute,
                scheduleEndMinute = record.scheduleEndMinute,
            )
        }
    }

    /**
     * Modes to store for an imported section, plus the report.
     * [installed] names `packageName/activityName/profile` triples present
     * on this device; entries outside it are kept and counted, not dropped.
     * Replace-all within the section: the caller stores exactly this list.
     */
    fun importModes(
        backupModes: List<BackupMode>,
        installed: Set<String>,
    ): Pair<List<LauncherMode>, ModesImportReport> {
        val stored = StoredModes(
            modes = backupModes.mapIndexed { index, mode ->
                ModeRecord(
                    id = mode.id,
                    name = mode.name,
                    position = index,
                    wallpaperRef = null,
                    scheduleDays = mode.scheduleDays?.sorted()?.joinToString(","),
                    scheduleStartMinute = mode.scheduleStartMinute,
                    scheduleEndMinute = mode.scheduleEndMinute,
                    nfcTagId = null,
                )
            },
            entries = backupModes.flatMap { mode ->
                mode.favourites.records(mode.id, ModeEntryList.Favourites) +
                    mode.hidden.records(mode.id, ModeEntryList.Hidden)
            },
            manualModeId = null,
        )
        val restored = LauncherModeStorage.unflatten(stored).modes
        val missing = restored.sumOf { mode ->
            (mode.favourites + mode.hidden).count { entry -> installedKey(entry) !in installed }
        }
        return restored to ModesImportReport(
            modesImported = restored.size,
            entriesKeptForMissingApps = missing,
        )
    }

    fun installedKey(entry: ModeEntry): String =
        "${entry.packageName}/${entry.activityName}/${entry.profileKind.name.lowercase()}"

    private fun List<ModeEntryRecord>.refsFor(modeId: String, list: ModeEntryList): List<AppReference> =
        filter { it.modeId == modeId && it.list == list }
            .sortedBy { it.position }
            .map { record ->
                AppReference(
                    packageName = record.packageName,
                    activityName = record.activityName,
                    profileKind = if (record.profile == LauncherModeStorage.PROFILE_WORK) {
                        BackupProfileKind.WORK
                    } else {
                        BackupProfileKind.PERSONAL
                    },
                )
            }

    private fun List<AppReference>.records(modeId: String, list: ModeEntryList): List<ModeEntryRecord> =
        mapIndexed { index, ref ->
            ModeEntryRecord(
                modeId = modeId,
                list = list,
                position = index,
                packageName = ref.packageName,
                activityName = ref.activityName,
                profile = if (ref.profileKind == BackupProfileKind.WORK) {
                    LauncherModeStorage.PROFILE_WORK
                } else {
                    LauncherModeStorage.PROFILE_PERSONAL
                },
            )
        }
}

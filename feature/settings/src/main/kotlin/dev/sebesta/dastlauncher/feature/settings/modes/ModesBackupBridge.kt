package dev.sebesta.dastlauncher.feature.settings.modes

import dev.sebesta.dastlauncher.core.model.LauncherMode
import dev.sebesta.dastlauncher.core.model.LauncherModeStorage
import dev.sebesta.dastlauncher.core.model.ModeEntryList
import dev.sebesta.dastlauncher.core.model.ModeEntryRecord
import dev.sebesta.dastlauncher.core.model.ModeRecord
import dev.sebesta.dastlauncher.core.model.StoredModes
import dev.sebesta.dastlauncher.data.backup.AppReference
import dev.sebesta.dastlauncher.data.backup.BackupMode
import dev.sebesta.dastlauncher.data.backup.ProfileKind as BackupProfileKind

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
                followsDoNotDisturb = record.followsDoNotDisturb,
                background = record.background,
                monochrome = record.monochrome,
                nfcTagId = record.nfcTagId,
            )
        }
    }

    fun importModes(backupModes: List<BackupMode>): List<LauncherMode> {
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
                    nfcTagId = mode.nfcTagId,
                    followsDoNotDisturb = mode.followsDoNotDisturb,
                    background = mode.background,
                    monochrome = mode.monochrome,
                )
            },
            entries = backupModes.flatMap { mode ->
                mode.favourites.records(mode.id, ModeEntryList.Favourites) +
                    mode.hidden.records(mode.id, ModeEntryList.Hidden)
            },
            manualModeId = null,
        )
        return LauncherModeStorage.unflatten(stored).modes
    }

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

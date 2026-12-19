package dev.sebesta.dastlauncher.data.library

import androidx.room3.Entity
import dev.sebesta.dastlauncher.core.model.ModeEntryList
import dev.sebesta.dastlauncher.core.model.ModeEntryRecord
import dev.sebesta.dastlauncher.core.model.ModeRecord

/*
 * Room rows for launcher modes (DB 3 -> 4). The row shape is exactly the
 * #465 codec record shape and the mapping below is 1:1 with no rules: caps,
 * dedup, Private Space dropping, clone-as-work, schedule sanity and
 * duplicate-tag handling all live in LauncherModeStorage, and the database
 * only ever receives codec records, so a private entry cannot be stored,
 * counted or restored through these tables.
 */

@Entity(tableName = "mode")
internal data class ModeEntity(
    @androidx.room3.PrimaryKey val id: String,
    val name: String,
    val position: Int,
    val wallpaperRef: String?,
    val scheduleDays: String?,
    val scheduleStartMinute: Int?,
    val scheduleEndMinute: Int?,
    val nfcTagId: String?,
) {
    // Redacted like the codec record: name, wallpaper ref and tag id never print.
    override fun toString(): String =
        "ModeEntity(position=$position, scheduled=${scheduleDays != null}, nfc=${nfcTagId != null})"
}

@Entity(
    tableName = "mode_entry",
    primaryKeys = ["modeId", "list", "position"],
)
internal data class ModeEntryEntity(
    val modeId: String,
    /** ModeEntryList wire name: `favourites` or `hidden`. */
    val list: String,
    val position: Int,
    val packageName: String,
    val activityName: String,
    /** `personal` or `work` only, ever; anything else is dropped by the codec on read. */
    val profile: String,
) {
    override fun toString(): String = "ModeEntryEntity(list=$list, position=$position, profile=$profile)"
}

internal fun ModeRecord.toEntity(): ModeEntity = ModeEntity(
    id = id,
    name = name,
    position = position,
    wallpaperRef = wallpaperRef,
    scheduleDays = scheduleDays,
    scheduleStartMinute = scheduleStartMinute,
    scheduleEndMinute = scheduleEndMinute,
    nfcTagId = nfcTagId,
)

internal fun ModeEntity.toRecord(): ModeRecord = ModeRecord(
    id = id,
    name = name,
    position = position,
    wallpaperRef = wallpaperRef,
    scheduleDays = scheduleDays,
    scheduleStartMinute = scheduleStartMinute,
    scheduleEndMinute = scheduleEndMinute,
    nfcTagId = nfcTagId,
)

internal fun ModeEntryRecord.toEntity(): ModeEntryEntity = ModeEntryEntity(
    modeId = modeId,
    list = list.wireName,
    position = position,
    packageName = packageName,
    activityName = activityName,
    profile = profile,
)

/** Null for an unknown list wire name (a newer version's list): dropped, never guessed. */
internal fun ModeEntryEntity.toRecordOrNull(): ModeEntryRecord? {
    val parsed = ModeEntryList.fromWireName(list) ?: return null
    return ModeEntryRecord(
        modeId = modeId,
        list = parsed,
        position = position,
        packageName = packageName,
        activityName = activityName,
        profile = profile,
    )
}

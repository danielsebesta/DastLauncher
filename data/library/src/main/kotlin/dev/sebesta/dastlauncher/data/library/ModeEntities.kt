package dev.sebesta.dastlauncher.data.library

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import dev.sebesta.dastlauncher.core.model.ModeEntryList
import dev.sebesta.dastlauncher.core.model.ModeEntryRecord
import dev.sebesta.dastlauncher.core.model.ModeRecord

@Entity(tableName = "mode")
internal data class ModeEntity(
    @PrimaryKey val id: String,
    val name: String,
    val position: Int,
    val wallpaperRef: String?,
    val scheduleDays: String?,
    val scheduleStartMinute: Int?,
    val scheduleEndMinute: Int?,
    val nfcTagId: String?,
    @ColumnInfo(defaultValue = "0") val followsDoNotDisturb: Boolean,
    val background: String?,
    @ColumnInfo(defaultValue = "0") val monochrome: Boolean,
) {
    override fun toString(): String =
        "ModeEntity(position=$position, scheduled=${scheduleDays != null}, nfc=${nfcTagId != null}, " +
            "followsDoNotDisturb=$followsDoNotDisturb)"
}

@Entity(
    tableName = "mode_entry",
    primaryKeys = ["modeId", "list", "position"],
)
internal data class ModeEntryEntity(
    val modeId: String,
    val list: String,
    val position: Int,
    val packageName: String,
    val activityName: String,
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
    followsDoNotDisturb = followsDoNotDisturb,
    background = background,
    monochrome = monochrome,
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
    followsDoNotDisturb = followsDoNotDisturb,
    background = background,
    monochrome = monochrome,
)

internal fun ModeEntryRecord.toEntity(): ModeEntryEntity = ModeEntryEntity(
    modeId = modeId,
    list = list.wireName,
    position = position,
    packageName = packageName,
    activityName = activityName,
    profile = profile,
)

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

package dev.sebesta.dastlauncher.core.model

enum class ModeEntryList(val wireName: String) {
    Favourites("favourites"),
    Hidden("hidden"),
    ;

    companion object {
        fun fromWireName(name: String?): ModeEntryList? = entries.firstOrNull { it.wireName == name }
    }
}

data class ModeRecord(
    val id: String,
    val name: String,
    val position: Int,
    val wallpaperRef: String? = null,
    val scheduleDays: String? = null,
    val scheduleStartMinute: Int? = null,
    val scheduleEndMinute: Int? = null,
    val nfcTagId: String? = null,
    val followsDoNotDisturb: Boolean = false,
    val background: String? = null,
    val monochrome: Boolean = false,
) {
    override fun toString(): String =
        "ModeRecord(position=$position, scheduled=${scheduleDays != null}, nfc=${nfcTagId != null}, " +
            "followsDoNotDisturb=$followsDoNotDisturb)"
}

data class ModeEntryRecord(
    val modeId: String,
    val list: ModeEntryList,
    val position: Int,
    val packageName: String,
    val activityName: String,
    val profile: String,
) {
    override fun toString(): String =
        "ModeEntryRecord(list=$list, position=$position, profile=$profile)"
}

data class StoredModes(
    val modes: List<ModeRecord> = emptyList(),
    val entries: List<ModeEntryRecord> = emptyList(),
    val manualModeId: String? = null,
) {
    override fun toString(): String =
        "StoredModes(modes=${modes.size}, entries=${entries.size}, manual=${manualModeId != null})"
}

data class RestoredModes(
    val modes: List<LauncherMode>,
    val manualModeId: String?,
)

object LauncherModeStorage {
    const val PROFILE_PERSONAL: String = "personal"
    const val PROFILE_WORK: String = "work"

    fun flatten(
        modes: List<LauncherMode>,
        manualModeId: String? = null,
        forBackup: Boolean = false,
    ): StoredModes {
        val usable = modes
            .map { it.sanitised() }
            .filter { it.id.isNotBlank() && it.name.isNotBlank() }
            .distinctBy { it.id }
            .take(LauncherMode.MAX_MODES)
        val seenTags = mutableSetOf<String>()
        val quietId = usable.firstOrNull { it.followsDoNotDisturb }?.id
        val records = usable.mapIndexed { index, mode ->
            val tag = mode.nfcTagId?.takeIf { seenTags.add(it) }
            ModeRecord(
                id = mode.id,
                name = mode.name,
                position = index,
                wallpaperRef = mode.wallpaperRef?.takeIf { !forBackup },
                scheduleDays = mode.schedule?.days?.sorted()?.joinToString(","),
                scheduleStartMinute = mode.schedule?.startMinute,
                scheduleEndMinute = mode.schedule?.endMinute,
                nfcTagId = tag,
                followsDoNotDisturb = mode.id == quietId,
                background = mode.background.name.takeUnless { mode.background == ModeBackground.Wallpaper },
                monochrome = mode.monochrome,
            )
        }
        val entries = usable.flatMap { mode ->
            mode.favourites.records(mode.id, ModeEntryList.Favourites) +
                mode.hidden.records(mode.id, ModeEntryList.Hidden)
        }
        return StoredModes(
            modes = records,
            entries = entries,
            manualModeId = manualModeId?.takeIf { id -> usable.any { it.id == id } },
        )
    }

    fun unflatten(stored: StoredModes): RestoredModes {
        val records = stored.modes
            .filter { it.id.isNotBlank() && it.name.isNotBlank() }
            .distinctBy { it.id }
            .sortedBy { it.position }
            .take(LauncherMode.MAX_MODES)
        val seenTags = mutableSetOf<String>()
        val quietId = records.firstOrNull { it.followsDoNotDisturb }?.id
        val modes = records.map { record ->
            LauncherMode(
                id = record.id,
                name = record.name,
                favourites = stored.entries.entriesFor(record.id, ModeEntryList.Favourites),
                hidden = stored.entries.entriesFor(record.id, ModeEntryList.Hidden),
                wallpaperRef = record.wallpaperRef?.takeIf { it.isNotBlank() },
                schedule = record.scheduleOrNull(),
                nfcTagId = record.nfcTagId?.takeIf { it.isNotBlank() && seenTags.add(it) },
                followsDoNotDisturb = record.id == quietId,
                background = ModeBackground.fromStored(record.background),
                monochrome = record.monochrome,
            ).sanitised()
        }
        return RestoredModes(
            modes = modes,
            manualModeId = stored.manualModeId?.takeIf { id -> modes.any { it.id == id } },
        )
    }

    private fun List<ModeEntry>.records(modeId: String, list: ModeEntryList): List<ModeEntryRecord> =
        mapIndexed { index, entry ->
            ModeEntryRecord(
                modeId = modeId,
                list = list,
                position = index,
                packageName = entry.packageName,
                activityName = entry.activityName,
                profile = if (entry.profileKind == ProfileKind.Personal) PROFILE_PERSONAL else PROFILE_WORK,
            )
        }

    private fun List<ModeEntryRecord>.entriesFor(modeId: String, list: ModeEntryList): List<ModeEntry> =
        filter { it.modeId == modeId && it.list == list }
            .sortedBy { it.position }
            .mapNotNull { record ->
                val kind = when (record.profile) {
                    PROFILE_PERSONAL -> ProfileKind.Personal
                    PROFILE_WORK -> ProfileKind.Work
                    else -> return@mapNotNull null
                }
                if (record.packageName.isBlank() || record.activityName.isBlank()) {
                    null
                } else {
                    ModeEntry(record.packageName, record.activityName, kind)
                }
            }

    private fun ModeRecord.scheduleOrNull(): ModeSchedule? {
        val daysRaw = scheduleDays ?: return null
        val start = scheduleStartMinute ?: return null
        val end = scheduleEndMinute ?: return null
        val days = daysRaw.split(",").map { it.trim().toIntOrNull() ?: return null }.toSet()
        if (days.isEmpty() || days.any { it !in ModeSchedule.MONDAY..ModeSchedule.SUNDAY }) return null
        if (start !in 0 until ModeSchedule.MINUTES_PER_DAY) return null
        if (end !in 0 until ModeSchedule.MINUTES_PER_DAY) return null
        return ModeSchedule(days = days, startMinute = start, endMinute = end)
    }
}

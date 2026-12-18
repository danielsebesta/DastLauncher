package dev.sebesta.dastlauncher.core.model

/*
 * The stored form of launcher modes (queue points 71-72, design in
 * modes-wiring/DESIGN.md): flat records a Room layer can write as rows and a
 * backup section can carry as records, with every privacy and shape rule in
 * this one pure place instead of repeated in SQL, JSON and UI code.
 *
 * Privacy contract, fail-closed in both directions:
 * - Flattening sanitises first, so a [ProfileKind.Private] entry is dropped
 *   before a record exists; there is no record shape that could name one
 *   and survive [unflatten], which drops private and unknown profiles too.
 * - A clone profile is stored as work, matching `:data:library`, so a mode
 *   entry restores to the same stored identity it was captured from.
 * - [forBackup] records carry neither the wallpaper reference (a device
 *   local URI that may not exist, or may name a private file, elsewhere)
 *   nor the NFC tag id (a hardware identifier of a tag the other device
 *   does not have). Both stay on the device that bound them.
 * - Record toString is redacted to counts and kinds: package names, the
 *   mode name and the tag id never print.
 *
 * Decoding never guesses: a record with a blank id or name, an unknown
 * profile, a duplicate id, or a schedule outside its ranges is dropped or
 * repaired exactly as documented per field, and caps always apply, so a
 * damaged or foreign store reads as fewer modes, never as a crash and
 * never as a mode the user did not make.
 */

/** Which list of a mode an entry record belongs to. Wire values are stable. */
enum class ModeEntryList(val wireName: String) {
    Favourites("favourites"),
    Hidden("hidden"),
    ;

    companion object {
        fun fromWireName(name: String?): ModeEntryList? = entries.firstOrNull { it.wireName == name }
    }
}

/** One mode as stored: scalars only, entries are separate [ModeEntryRecord]s. */
data class ModeRecord(
    val id: String,
    val name: String,
    /** Position in the user's mode list, 0-based; ties keep record order. */
    val position: Int,
    val wallpaperRef: String? = null,
    /** ISO day numbers 1..7 joined by commas, or null when unscheduled. */
    val scheduleDays: String? = null,
    val scheduleStartMinute: Int? = null,
    val scheduleEndMinute: Int? = null,
    val nfcTagId: String? = null,
) {
    override fun toString(): String =
        "ModeRecord(position=$position, scheduled=${scheduleDays != null}, nfc=${nfcTagId != null})"
}

/** One favourite or hidden entry of one mode, at its position in that list. */
data class ModeEntryRecord(
    val modeId: String,
    val list: ModeEntryList,
    val position: Int,
    val packageName: String,
    val activityName: String,
    /** `personal` or `work` only; anything else is dropped on read. */
    val profile: String,
) {
    override fun toString(): String =
        "ModeEntryRecord(list=$list, position=$position, profile=$profile)"
}

/** Everything mode storage holds: the modes, their entries, the manual override. */
data class StoredModes(
    val modes: List<ModeRecord> = emptyList(),
    val entries: List<ModeEntryRecord> = emptyList(),
    /** The manually chosen mode, or null for automatic (NFC, then schedule). */
    val manualModeId: String? = null,
) {
    override fun toString(): String =
        "StoredModes(modes=${modes.size}, entries=${entries.size}, manual=${manualModeId != null})"
}

/** The modes a store read produced, plus the manual override that still names one. */
data class RestoredModes(
    val modes: List<LauncherMode>,
    val manualModeId: String?,
)

object LauncherModeStorage {
    const val PROFILE_PERSONAL: String = "personal"
    const val PROFILE_WORK: String = "work"

    /**
     * The records safe to store. Sanitised and capped; duplicate mode ids
     * keep the first, a duplicate NFC tag keeps the first binding and
     * clears the rest, and a manual override naming no stored mode is
     * dropped instead of pointing at nothing. With [forBackup], wallpaper
     * references and NFC tag ids are stripped (see the file contract).
     */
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
        val records = usable.mapIndexed { index, mode ->
            val tag = mode.nfcTagId?.takeIf { !forBackup && seenTags.add(it) }
            ModeRecord(
                id = mode.id,
                name = mode.name,
                position = index,
                wallpaperRef = mode.wallpaperRef?.takeIf { !forBackup },
                scheduleDays = mode.schedule?.days?.sorted()?.joinToString(","),
                scheduleStartMinute = mode.schedule?.startMinute,
                scheduleEndMinute = mode.schedule?.endMinute,
                nfcTagId = tag,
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

    /**
     * Modes from stored records. Entry order is by position, ties keep
     * record order; private, unknown-profile, blank and duplicate entries
     * are dropped, caps apply, and an invalid schedule (bad days, minutes
     * out of range, only some fields present) drops the schedule, never
     * the whole mode. A duplicate NFC tag keeps the first binding.
     */
    fun unflatten(stored: StoredModes): RestoredModes {
        val records = stored.modes
            .filter { it.id.isNotBlank() && it.name.isNotBlank() }
            .distinctBy { it.id }
            .sortedBy { it.position }
            .take(LauncherMode.MAX_MODES)
        val seenTags = mutableSetOf<String>()
        val modes = records.map { record ->
            LauncherMode(
                id = record.id,
                name = record.name,
                favourites = stored.entries.entriesFor(record.id, ModeEntryList.Favourites),
                hidden = stored.entries.entriesFor(record.id, ModeEntryList.Hidden),
                wallpaperRef = record.wallpaperRef?.takeIf { it.isNotBlank() },
                schedule = record.scheduleOrNull(),
                nfcTagId = record.nfcTagId?.takeIf { it.isNotBlank() && seenTags.add(it) },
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
                // Sanitised already dropped Private; a clone is stored as work.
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

                    // Private, unknown or from a newer version: never stored, never restored.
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

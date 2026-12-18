package dev.sebesta.dastlauncher.core.model

/*
 * Launcher modes (eight-proposals batch a): named sets of favourites, hidden
 * apps and an optional wallpaper reference, switched manually, by schedule or
 * by an NFC tag. Pure decision logic only; storage, wallpaper application and
 * NFC reading belong to the Android layer.
 *
 * Privacy contract:
 * - A mode never stores a [ProfileKind.Private] entry. [LauncherMode.sanitised]
 *   drops private entries, so a mode can travel in the user's own backup
 *   without naming a Private Space package.
 * - Location is not part of this model at all. A future location trigger must
 *   be opt-in and evaluated on-device; nothing here can leak a place.
 * - [LauncherMode.toString] is redacted to counts, so entry package names
 *   cannot reach a log line through this model.
 */

/** One app a mode shows or hides, named the way backups name apps. */
data class ModeEntry(
    val packageName: String,
    val activityName: String,
    val profileKind: ProfileKind,
) {
    override fun toString(): String = "ModeEntry(profileKind=$profileKind)"
}

/**
 * When a mode turns itself on. [days] uses ISO day numbers, 1 = Monday to
 * 7 = Sunday. An end at or before the start crosses midnight, so a window of
 * 22:00 to 07:00 covers the night; the day set names the day the window
 * starts.
 */
data class ModeSchedule(
    val days: Set<Int>,
    val startMinute: Int,
    val endMinute: Int,
) {
    init {
        require(days.all { it in MONDAY..SUNDAY }) { "days must be ISO day numbers" }
        require(startMinute in 0 until MINUTES_PER_DAY) { "startMinute out of range" }
        require(endMinute in 0 until MINUTES_PER_DAY) { "endMinute out of range" }
    }

    /** Whether the window covers [day] at [minute] of that day. */
    fun covers(day: Int, minute: Int): Boolean {
        if (day !in MONDAY..SUNDAY || minute !in 0 until MINUTES_PER_DAY) return false
        return if (endMinute > startMinute) {
            day in days && minute in startMinute until endMinute
        } else {
            // Overnight: the evening part belongs to a listed day, the early
            // part to the day after a listed day.
            (day in days && minute >= startMinute) ||
                (previousDay(day) in days && minute < endMinute)
        }
    }

    private fun previousDay(day: Int): Int = if (day == MONDAY) SUNDAY else day - 1

    companion object {
        private const val HOURS_PER_DAY: Int = 24
        private const val MINUTES_PER_HOUR: Int = 60
        const val MONDAY: Int = 1
        const val SUNDAY: Int = 7
        const val MINUTES_PER_DAY: Int = HOURS_PER_DAY * MINUTES_PER_HOUR
    }
}

/** One named mode. [wallpaperRef] is an opaque reference the Android layer resolves. */
data class LauncherMode(
    val id: String,
    val name: String,
    val favourites: List<ModeEntry> = emptyList(),
    val hidden: List<ModeEntry> = emptyList(),
    val wallpaperRef: String? = null,
    val schedule: ModeSchedule? = null,
    val nfcTagId: String? = null,
) {
    /**
     * The form safe to store and back up: trimmed name, private entries
     * dropped, duplicates removed keeping first order, caps applied.
     */
    fun sanitised(): LauncherMode = copy(
        name = name.trim().take(MAX_NAME_LENGTH),
        favourites = favourites.sanitisedEntries(),
        hidden = hidden.sanitisedEntries(),
        wallpaperRef = wallpaperRef?.takeIf { it.isNotBlank() },
        nfcTagId = nfcTagId?.takeIf { it.isNotBlank() },
    )

    override fun toString(): String =
        "LauncherMode(id=$id, favourites=${favourites.size}, hidden=${hidden.size}, " +
            "scheduled=${schedule != null}, nfc=${nfcTagId != null})"

    private fun List<ModeEntry>.sanitisedEntries(): List<ModeEntry> =
        filter { it.profileKind != ProfileKind.Private }
            .filter { it.packageName.isNotBlank() && it.activityName.isNotBlank() }
            .distinct()
            .take(MAX_ENTRIES)

    companion object {
        const val MAX_NAME_LENGTH: Int = 40
        const val MAX_ENTRIES: Int = 512
        const val MAX_MODES: Int = 16
    }
}

/** Why the active mode is the active mode, for an honest settings summary. */
enum class ModeActivation {
    Manual,
    Nfc,
    Schedule,
    None,
}

data class ActiveMode(
    val mode: LauncherMode?,
    val activation: ModeActivation,
)

/**
 * Picks the active mode. Priority is manual override, then the mode bound to
 * a just-tapped NFC tag, then the first scheduled mode covering now. No match
 * means no mode: the launcher shows its ordinary favourites, never a guess.
 */
object LauncherModes {
    fun active(
        modes: List<LauncherMode>,
        manualModeId: String? = null,
        tappedNfcTagId: String? = null,
        day: Int,
        minute: Int,
    ): ActiveMode {
        val usable = modes.take(LauncherMode.MAX_MODES)
        val manual = usable.firstOrNull { it.id == manualModeId }
        val nfc = tappedNfcTagId?.let { tag -> usable.firstOrNull { it.nfcTagId == tag } }
        val scheduled = usable.firstOrNull { it.schedule?.covers(day, minute) == true }
        return when {
            manual != null -> ActiveMode(manual, ModeActivation.Manual)
            nfc != null -> ActiveMode(nfc, ModeActivation.Nfc)
            scheduled != null -> ActiveMode(scheduled, ModeActivation.Schedule)
            else -> ActiveMode(null, ModeActivation.None)
        }
    }

    /** Modes safe to write into the user's own backup: sanitised, capped. */
    fun backupEligible(modes: List<LauncherMode>): List<LauncherMode> =
        modes.take(LauncherMode.MAX_MODES).map { it.sanitised() }
}

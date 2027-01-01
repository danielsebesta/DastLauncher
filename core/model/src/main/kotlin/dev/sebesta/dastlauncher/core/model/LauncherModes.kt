package dev.sebesta.dastlauncher.core.model

data class ModeEntry(
    val packageName: String,
    val activityName: String,
    val profileKind: ProfileKind,
) {
    override fun toString(): String = "ModeEntry(profileKind=$profileKind)"
}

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

    fun covers(day: Int, minute: Int): Boolean {
        if (day !in MONDAY..SUNDAY || minute !in 0 until MINUTES_PER_DAY) return false
        return if (endMinute > startMinute) {
            day in days && minute in startMinute until endMinute
        } else {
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

data class LauncherMode(
    val id: String,
    val name: String,
    val favourites: List<ModeEntry> = emptyList(),
    val hidden: List<ModeEntry> = emptyList(),
    val wallpaperRef: String? = null,
    val schedule: ModeSchedule? = null,
    val nfcTagId: String? = null,
    val followsDoNotDisturb: Boolean = false,
    val background: ModeBackground = ModeBackground.Wallpaper,
) {
    fun sanitised(): LauncherMode = copy(
        name = name.trim().take(MAX_NAME_LENGTH),
        favourites = favourites.sanitisedEntries(),
        hidden = hidden.sanitisedEntries(),
        wallpaperRef = wallpaperRef?.takeIf { it.isNotBlank() },
        nfcTagId = nfcTagId?.takeIf { it.isNotBlank() },
    )

    override fun toString(): String =
        "LauncherMode(id=$id, favourites=${favourites.size}, hidden=${hidden.size}, " +
            "scheduled=${schedule != null}, nfc=${nfcTagId != null}, followsDoNotDisturb=$followsDoNotDisturb)"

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

enum class ModeActivation {
    Manual,
    Nfc,
    DoNotDisturb,
    Schedule,
    None,
}

data class ActiveMode(
    val mode: LauncherMode?,
    val activation: ModeActivation,
)

object LauncherModes {
    const val NO_MODE: String = "no-mode"

    fun active(
        modes: List<LauncherMode>,
        manualModeId: String? = null,
        tappedNfcTagId: String? = null,
        day: Int,
        minute: Int,
        doNotDisturbOn: Boolean = false,
    ): ActiveMode {
        if (manualModeId == NO_MODE) return ActiveMode(null, ModeActivation.None)
        val usable = modes.take(LauncherMode.MAX_MODES)
        val manual = usable.firstOrNull { it.id == manualModeId }
        val nfc = tappedNfcTagId?.let { tag -> usable.firstOrNull { it.nfcTagId == tag } }
        val quiet = usable.firstOrNull { doNotDisturbOn && it.followsDoNotDisturb }
        val scheduled = usable.firstOrNull { it.schedule?.covers(day, minute) == true }
        return when {
            manual != null -> ActiveMode(manual, ModeActivation.Manual)
            nfc != null -> ActiveMode(nfc, ModeActivation.Nfc)
            quiet != null -> ActiveMode(quiet, ModeActivation.DoNotDisturb)
            scheduled != null -> ActiveMode(scheduled, ModeActivation.Schedule)
            else -> ActiveMode(null, ModeActivation.None)
        }
    }

    fun backupEligible(modes: List<LauncherMode>): List<LauncherMode> =
        modes.take(LauncherMode.MAX_MODES).map { it.sanitised() }
}

package dev.sebesta.dastlauncher.core.model

/*
 * Scheduled encrypted backup (eight-proposals batch b): pure due-date and
 * rotation decisions for an automatic backup into a user-chosen SAF folder.
 *
 * Safety contract:
 * - The password is never part of this model. [ScheduledBackupPlan.passwordReady]
 *   only records that the user has set one up for the Android layer to ask
 *   for; there is no field a password could be stored in, logged from or
 *   backed up through.
 * - A run is due only when a folder is chosen and a password is ready. A
 *   missed run catches up once, never in a burst.
 * - Rotation only ever deletes files the caller marks as this schedule's own
 *   backups, and always keeps the newest [ScheduledBackupPlan.retention].
 * - Failure is the only event worth a notification; success stays silent.
 *   [ScheduledBackupOutcome.notifyUser] encodes exactly that.
 *
 * Times are epoch days and minutes of day in the user's local zone, resolved
 * by the Android layer, so daylight-saving changes cannot shift a run by an
 * hour twice.
 */

private const val DAILY_DAYS: Long = 1
private const val WEEKLY_DAYS: Long = 7

enum class BackupFrequency(val days: Long) {
    Daily(DAILY_DAYS),
    Weekly(WEEKLY_DAYS),
}

data class ScheduledBackupPlan(
    val enabled: Boolean = false,
    val frequency: BackupFrequency = BackupFrequency.Weekly,
    val minuteOfDay: Int = DEFAULT_MINUTE,
    val retention: Int = DEFAULT_RETENTION,
    val folderChosen: Boolean = false,
    val passwordReady: Boolean = false,
    val lastSuccessEpochDay: Long? = null,
) {
    init {
        require(minuteOfDay in 0 until ModeSchedule.MINUTES_PER_DAY) { "minuteOfDay out of range" }
        require(retention in 1..MAX_RETENTION) { "retention out of range" }
    }

    /** Whether a backup should run at [epochDay] and [minute] of that day. */
    fun isDue(epochDay: Long, minute: Int): Boolean {
        if (!enabled || !folderChosen || !passwordReady) return false
        val last = lastSuccessEpochDay ?: return minute >= minuteOfDay
        val elapsed = epochDay - last
        if (elapsed < frequency.days) return false
        // On the due day itself, wait for the chosen time; after it, a missed
        // run catches up at the first opportunity instead of being skipped.
        return elapsed > frequency.days || minute >= minuteOfDay
    }

    /** The next epoch day a run falls due, or null while the plan cannot run. */
    fun nextDueEpochDay(todayEpochDay: Long): Long? {
        if (!enabled || !folderChosen || !passwordReady) return null
        val last = lastSuccessEpochDay ?: return todayEpochDay
        return maxOf(last + frequency.days, todayEpochDay)
    }

    companion object {
        /** 03:30 local: the phone is usually idle and charging. */
        const val DEFAULT_MINUTE: Int = 3 * 60 + 30
        const val DEFAULT_RETENTION: Int = 4
        const val MAX_RETENTION: Int = 30
    }
}

/** One file in the backup folder, as the Android layer lists it. */
data class BackupFolderFile(
    val name: String,
    val modifiedEpochMillis: Long,
    /** True only for files this schedule wrote; anything else is untouchable. */
    val isOwnBackup: Boolean,
) {
    override fun toString(): String = "BackupFolderFile(own=$isOwnBackup)"
}

object ScheduledBackupRotation {
    /**
     * Files to delete so the newest [retention] own backups stay. Foreign
     * files are never returned, however old they are.
     */
    fun toDelete(files: List<BackupFolderFile>, retention: Int): List<BackupFolderFile> {
        require(retention in 1..ScheduledBackupPlan.MAX_RETENTION) { "retention out of range" }
        return files
            .filter { it.isOwnBackup }
            .sortedByDescending { it.modifiedEpochMillis }
            .drop(retention)
    }
}

enum class ScheduledBackupOutcome(val notifyUser: Boolean) {
    Success(notifyUser = false),
    FolderUnavailable(notifyUser = true),
    PasswordUnavailable(notifyUser = true),
    WriteFailed(notifyUser = true),
}

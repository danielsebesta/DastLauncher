package dev.sebesta.dastlauncher.core.model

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

    fun isDue(epochDay: Long, minute: Int): Boolean {
        if (!enabled || !folderChosen || !passwordReady) return false
        val last = lastSuccessEpochDay ?: return minute >= minuteOfDay
        val elapsed = epochDay - last
        if (elapsed < frequency.days) return false
        return elapsed > frequency.days || minute >= minuteOfDay
    }

    fun nextDueEpochDay(todayEpochDay: Long): Long? {
        if (!enabled || !folderChosen || !passwordReady) return null
        val last = lastSuccessEpochDay ?: return todayEpochDay
        return maxOf(last + frequency.days, todayEpochDay)
    }

    companion object {
        const val DEFAULT_MINUTE: Int = 3 * 60 + 30
        const val DEFAULT_RETENTION: Int = 4
        const val MAX_RETENTION: Int = 30
    }
}

data class BackupFolderFile(
    val name: String,
    val modifiedEpochMillis: Long,
    val isOwnBackup: Boolean,
) {
    override fun toString(): String = "BackupFolderFile(own=$isOwnBackup)"
}

object ScheduledBackupRotation {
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

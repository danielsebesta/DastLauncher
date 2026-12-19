package dev.sebesta.dastlauncher.data.library

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "launch_history")
internal data class LaunchHistoryEntity(
    @PrimaryKey val identity: String,
    val packageName: String,
    val activityClass: String,
    val profile: String,
    val score: Double,
    val lastLaunchedMillis: Long,
) {
    fun toEntry(): LaunchHistoryEntry = LaunchHistoryEntry(
        key = AppKey(
            packageName = packageName,
            activityClass = activityClass,
            profile = parseProfile(profile),
        ),
        score = score,
        lastLaunchedMillis = lastLaunchedMillis,
    )
}

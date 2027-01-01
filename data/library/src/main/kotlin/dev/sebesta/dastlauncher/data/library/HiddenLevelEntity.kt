package dev.sebesta.dastlauncher.data.library

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import dev.sebesta.dastlauncher.core.model.HiddenLevel

@Entity(tableName = "hidden_level")
internal data class HiddenLevelEntity(
    @PrimaryKey val identity: String,
    val packageName: String,
    val activityClass: String,
    val profile: String,
    val level: String,
)

internal fun HiddenLevelEntity.toHiddenApp(): HiddenApp = HiddenApp(
    key = AppKey(
        packageName = packageName,
        activityClass = activityClass,
        profile = parseProfile(profile),
    ),
    level = when (level) {
        HIDDEN_SEARCH_ONLY -> HiddenLevel.SearchOnly
        HIDDEN_NEVER -> HiddenLevel.Never
        else -> error("Unexpected hidden level $level")
    },
)

internal fun AppKey.toHiddenEntity(identity: String, level: String): HiddenLevelEntity = HiddenLevelEntity(
    identity = identity,
    packageName = packageName,
    activityClass = activityClass,
    profile = checkNotNull(profile.stored()),
    level = level,
)

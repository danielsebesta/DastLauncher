package dev.sebesta.dastlauncher.data.library

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "listed_shortcut")
internal data class ListedShortcutEntity(
    @PrimaryKey val identity: String,
    val packageName: String,
    val shortcutId: String,
    val profile: String,
)

internal fun ListedShortcutEntity.toKey(): ShortcutKey = ShortcutKey(
    packageName = packageName,
    shortcutId = shortcutId,
    profile = parseProfile(profile),
)

internal fun ShortcutKey.toListedEntity(identity: String): ListedShortcutEntity = ListedShortcutEntity(
    identity = identity,
    packageName = packageName,
    shortcutId = shortcutId,
    profile = checkNotNull(profile.stored()),
)

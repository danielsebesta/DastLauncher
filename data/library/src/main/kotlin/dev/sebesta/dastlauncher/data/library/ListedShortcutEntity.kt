package dev.sebesta.dastlauncher.data.library

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * A shortcut another app asked DastLauncher to pin (a PWA from a browser, for example). Listed shortcuts belong
 * to the alphabetical list whether or not they are also favourites, so removing one from favourites never loses it.
 */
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

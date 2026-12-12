package dev.sebesta.dastlauncher.data.library

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey

@Entity(
    tableName = "favourite_slot",
    indices = [
        Index(value = ["position"], unique = true),
    ],
)
internal data class FavouriteSlotEntity(
    @PrimaryKey val identity: String,
    val position: Int,
    val kind: String,
    val packageName: String?,
    val activityClass: String?,
    val shortcutId: String?,
    val profile: String?,
    val folderId: Long?,
)

internal fun FavouriteSlotEntity.toItem(): FavouriteItem = when (kind) {
    KIND_APP -> FavouriteItem.App(
        AppKey(
            packageName = checkNotNull(packageName),
            activityClass = checkNotNull(activityClass),
            profile = parseProfile(checkNotNull(profile)),
        ),
    )

    KIND_SHORTCUT -> FavouriteItem.Shortcut(
        ShortcutKey(
            packageName = checkNotNull(packageName),
            shortcutId = checkNotNull(shortcutId),
            profile = parseProfile(checkNotNull(profile)),
        ),
    )

    KIND_FOLDER -> FavouriteItem.Folder(checkNotNull(folderId))

    else -> error("Unexpected favourite kind $kind")
}

internal fun LibraryTarget.toSlot(position: Int, identity: String): FavouriteSlotEntity = when (this) {
    is LibraryTarget.App -> FavouriteSlotEntity(
        identity = identity,
        position = position,
        kind = KIND_APP,
        packageName = key.packageName,
        activityClass = key.activityClass,
        shortcutId = null,
        profile = checkNotNull(key.profile.stored()),
        folderId = null,
    )

    is LibraryTarget.Shortcut -> FavouriteSlotEntity(
        identity = identity,
        position = position,
        kind = KIND_SHORTCUT,
        packageName = key.packageName,
        activityClass = null,
        shortcutId = key.shortcutId,
        profile = checkNotNull(key.profile.stored()),
        folderId = null,
    )
}

internal fun folderSlot(folderId: Long, position: Int): FavouriteSlotEntity = FavouriteSlotEntity(
    identity = folderIdentity(folderId),
    position = position,
    kind = KIND_FOLDER,
    packageName = null,
    activityClass = null,
    shortcutId = null,
    profile = null,
    folderId = folderId,
)

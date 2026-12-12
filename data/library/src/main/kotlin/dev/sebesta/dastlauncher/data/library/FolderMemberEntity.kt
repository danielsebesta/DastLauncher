package dev.sebesta.dastlauncher.data.library

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index

@Entity(
    tableName = "folder_member",
    primaryKeys = ["folderId", "identity"],
    foreignKeys = [
        ForeignKey(
            entity = FolderEntity::class,
            parentColumns = ["id"],
            childColumns = ["folderId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("folderId")],
)
internal data class FolderMemberEntity(
    val folderId: Long,
    val position: Int,
    val identity: String,
    val kind: String,
    val packageName: String,
    val activityClass: String?,
    val shortcutId: String?,
    val profile: String,
)

internal fun FolderMemberEntity.toMember(): FolderMember = when (kind) {
    KIND_APP -> FolderMember.App(
        AppKey(
            packageName = packageName,
            activityClass = checkNotNull(activityClass),
            profile = parseProfile(profile),
        ),
    )

    KIND_SHORTCUT -> FolderMember.Shortcut(
        ShortcutKey(
            packageName = packageName,
            shortcutId = checkNotNull(shortcutId),
            profile = parseProfile(profile),
        ),
    )

    else -> error("Unexpected folder member kind $kind")
}

internal fun LibraryTarget.toMemberEntity(folderId: Long, position: Int, identity: String): FolderMemberEntity =
    when (this) {
        is LibraryTarget.App -> FolderMemberEntity(
            folderId = folderId,
            position = position,
            identity = identity,
            kind = KIND_APP,
            packageName = key.packageName,
            activityClass = key.activityClass,
            shortcutId = null,
            profile = checkNotNull(key.profile.stored()),
        )

        is LibraryTarget.Shortcut -> FolderMemberEntity(
            folderId = folderId,
            position = position,
            identity = identity,
            kind = KIND_SHORTCUT,
            packageName = key.packageName,
            activityClass = null,
            shortcutId = key.shortcutId,
            profile = checkNotNull(key.profile.stored()),
        )
    }

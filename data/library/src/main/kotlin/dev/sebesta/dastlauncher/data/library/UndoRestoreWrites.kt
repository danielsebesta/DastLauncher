package dev.sebesta.dastlauncher.data.library

import androidx.room3.withWriteTransaction

internal suspend fun LibraryDatabase.insertFavouriteAt(target: LibraryTarget, index: Int): Boolean {
    val identity = target.identity() ?: return false
    return withWriteTransaction {
        val slots = favouriteDao().list()
        if (slots.any { it.identity == identity }) {
            true
        } else {
            val restored = slots.toMutableList()
            restored.add(index.coerceIn(0, restored.size), target.toSlot(position = 0, identity = identity))
            favouriteDao().rewrite(restored)
            true
        }
    }
}

internal suspend fun LibraryDatabase.insertFolderMemberAt(
    folderId: Long,
    member: LibraryTarget,
    index: Int,
): Boolean {
    val identity = member.identity() ?: return false
    return withWriteTransaction {
        if (folderDao().listFolders().none { it.id == folderId }) {
            false
        } else {
            val members = membersOf(folderId)
            if (members.any { it.identity == identity }) {
                true
            } else {
                val restored = members.toMutableList()
                restored.add(
                    index.coerceIn(0, restored.size),
                    member.toMemberEntity(folderId, position = 0, identity = identity),
                )
                rewriteMembers(folderId, restored)
                true
            }
        }
    }
}

internal suspend fun LibraryDatabase.restoreFolder(
    folderId: Long,
    name: String,
    members: List<LibraryTarget>,
    favouriteIndex: Int?,
): Boolean {
    if (folderId <= 0 || members.isEmpty()) return false
    val folderName = normalisedFolderName(name) ?: return false
    val identities = members.map { it.identity() ?: return false }
    if (identities.distinct().size != identities.size) return false
    if (favouriteIndex != null && favouriteIndex < 0) return false
    return withWriteTransaction {
        if (folderDao().listFolders().any { it.id == folderId }) {
            false
        } else {
            folderDao().insertFolder(FolderEntity(id = folderId, name = folderName))
            folderDao().insertMembers(
                members.mapIndexed { index, member ->
                    member.toMemberEntity(folderId, position = index, identity = identities[index])
                },
            )
            if (favouriteIndex != null) {
                val slots = favouriteDao().list()
                if (slots.none { it.folderId == folderId }) {
                    val restored = slots.toMutableList()
                    restored.add(
                        favouriteIndex.coerceIn(0, restored.size),
                        folderSlot(folderId, position = 0),
                    )
                    favouriteDao().rewrite(restored)
                }
            }
            true
        }
    }
}

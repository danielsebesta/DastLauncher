package dev.sebesta.dastlauncher.data.library

import androidx.room3.withWriteTransaction

internal suspend fun LibraryDatabase.createFolder(name: String, member: LibraryTarget): Long? {
    val folderName = normalisedFolderName(name) ?: return null
    val identity = member.identity() ?: return null
    return withWriteTransaction {
        val folderId = folderDao().insertFolder(FolderEntity(name = folderName))
        folderDao().insertMembers(listOf(member.toMemberEntity(folderId, position = 0, identity = identity)))
        favouriteDao().insert(folderSlot(folderId, position = favouriteDao().list().size))
        folderId
    }
}

internal suspend fun LibraryDatabase.renameFolder(folderId: Long, name: String): Boolean {
    val folderName = normalisedFolderName(name) ?: return false
    return folderDao().rename(folderId, folderName) > 0
}

internal suspend fun LibraryDatabase.deleteFolder(folderId: Long): Boolean = withWriteTransaction {
    if (folderDao().listFolders().none { it.id == folderId }) return@withWriteTransaction false
    val shortcutIdentities = membersOf(folderId).filter { it.kind == KIND_SHORTCUT }.map { it.identity }
    folderDao().deleteFolder(folderId)
    favouriteDao().rewrite(favouriteDao().list().filter { it.folderId != folderId })
    shortcutIdentities.forEach { identity -> deleteShortcutLabelIfUnpinned(identity) }
    true
}

internal suspend fun LibraryDatabase.addFolderMember(folderId: Long, member: LibraryTarget): Boolean {
    val identity = member.identity() ?: return false
    return withWriteTransaction {
        if (folderDao().listFolders().none { it.id == folderId }) {
            false
        } else {
            val members = membersOf(folderId)
            if (members.any { it.identity == identity }) {
                false
            } else {
                folderDao().insertMembers(listOf(member.toMemberEntity(folderId, members.size, identity)))
                true
            }
        }
    }
}

internal suspend fun LibraryDatabase.removeFolderMember(folderId: Long, member: LibraryTarget): Boolean {
    val identity = member.identity() ?: return false
    return withWriteTransaction {
        val members = membersOf(folderId)
        when {
            members.none { it.identity == identity } -> false

            members.size == 1 -> deleteFolder(folderId)

            else -> {
                rewriteMembers(folderId, members.filter { it.identity != identity })
                if (member is LibraryTarget.Shortcut) deleteShortcutLabelIfUnpinned(identity)
                true
            }
        }
    }
}

internal suspend fun LibraryDatabase.moveFolderMember(folderId: Long, member: LibraryTarget, toIndex: Int): Boolean {
    val identity = member.identity() ?: return false
    return withWriteTransaction {
        val members = membersOf(folderId)
        val fromIndex = members.indexOfFirst { it.identity == identity }
        if (fromIndex < 0 || toIndex !in members.indices) {
            false
        } else {
            if (fromIndex != toIndex) {
                val reordered = members.toMutableList()
                reordered.add(toIndex, reordered.removeAt(fromIndex))
                rewriteMembers(folderId, reordered)
            }
            true
        }
    }
}

internal suspend fun LibraryDatabase.membersOf(folderId: Long): List<FolderMemberEntity> =
    folderDao().listMembers().filter { it.folderId == folderId }.sortedBy { it.position }

internal suspend fun LibraryDatabase.rewriteMembers(folderId: Long, members: List<FolderMemberEntity>) {
    folderDao().deleteMembersOfFolder(folderId)
    if (members.isEmpty()) return
    folderDao().insertMembers(members.mapIndexed { index, member -> member.copy(position = index) })
}

/** A folder name is trimmed and must stay non-empty. */
internal fun normalisedFolderName(raw: String): String? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty() || trimmed.length > MAX_FOLDER_NAME_LENGTH) return null
    return trimmed
}

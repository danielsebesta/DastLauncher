package dev.sebesta.dastlauncher.data.library

import androidx.room3.withWriteTransaction
import kotlinx.coroutines.flow.first

internal suspend fun LibraryDatabase.snapshotShortcut(key: ShortcutKey): ShortcutSnapshot? {
    val identity = key.identity() ?: return null
    return withWriteTransaction {
        val slots = favouriteDao().list()
        val folders = folderDao().listFolders().associateBy { it.id }
        val memberships = folderDao().listMembers()
            .filter { it.identity == identity }
            .mapNotNull { member ->
                val folder = folders[member.folderId] ?: return@mapNotNull null
                ShortcutSnapshot.FolderMembership(
                    folderId = folder.id,
                    folderName = folder.name,
                    memberIndex = member.position,
                    folderFavouriteIndex = slots.indexOfFirst { it.folderId == folder.id }
                        .takeIf { it >= 0 },
                )
            }
        val wasListed = listedShortcutDao().list().any { it.identity == identity }
        val favouriteIndex = slots.indexOfFirst { it.identity == identity }.takeIf { it >= 0 }
        if (!wasListed && favouriteIndex == null && memberships.isEmpty()) {
            null
        } else {
            ShortcutSnapshot(
                key = key,
                wasListed = wasListed,
                favouriteIndex = favouriteIndex,
                folders = memberships,
                customLabel = customisationDao().observeLabels().first()
                    .firstOrNull { it.identity == identity }?.label,
            )
        }
    }
}

internal suspend fun LibraryDatabase.restoreShortcut(snapshot: ShortcutSnapshot): Boolean {
    val identity = snapshot.key.identity() ?: return false
    val target = LibraryTarget.Shortcut(snapshot.key)
    return withWriteTransaction {
        if (snapshot.wasListed) {
            listedShortcutDao().insert(snapshot.key.toListedEntity(identity))
        }
        snapshot.folders.forEach { membership -> restoreMembership(membership, target, identity) }
        snapshot.favouriteIndex?.let { index ->
            val slots = favouriteDao().list()
            if (slots.none { it.identity == identity }) {
                val restored = slots.toMutableList()
                restored.add(index.coerceIn(0, restored.size), target.toSlot(position = 0, identity = identity))
                favouriteDao().rewrite(restored)
            }
        }
        snapshot.customLabel?.let { label ->
            customisationDao().upsertLabel(target.toLabelEntity(identity, label))
        }
        true
    }
}

private suspend fun LibraryDatabase.restoreMembership(
    membership: ShortcutSnapshot.FolderMembership,
    target: LibraryTarget.Shortcut,
    identity: String,
) {
    val folderExists = folderDao().listFolders().any { it.id == membership.folderId }
    if (!folderExists) {
        folderDao().insertFolder(FolderEntity(id = membership.folderId, name = membership.folderName))
        val slots = favouriteDao().list()
        if (slots.none { it.folderId == membership.folderId }) {
            val restored = slots.toMutableList()
            val index = (membership.folderFavouriteIndex ?: restored.size).coerceIn(0, restored.size)
            restored.add(index, folderSlot(membership.folderId, position = 0))
            favouriteDao().rewrite(restored)
        }
    }
    val members = membersOf(membership.folderId)
    if (members.none { it.identity == identity }) {
        val restored = members.toMutableList()
        val index = membership.memberIndex.coerceIn(0, restored.size)
        restored.add(index, target.toMemberEntity(membership.folderId, position = 0, identity = identity))
        rewriteMembers(membership.folderId, restored)
    }
}

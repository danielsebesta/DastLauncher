package dev.sebesta.dastlauncher.data.library

internal fun assembleFolders(
    folders: List<FolderEntity>,
    members: List<FolderMemberEntity>,
    slots: List<FavouriteSlotEntity>,
): List<Folder> {
    val byId = folders.associate { folder ->
        val folderMembers = members
            .filter { it.folderId == folder.id }
            .sortedBy { it.position }
            .map { it.toMember() }
        folder.id to Folder(id = folder.id, name = folder.name, members = folderMembers)
    }
    val inOrder = slots.mapNotNull { slot -> slot.folderId?.let(byId::get) }
    val placed = inOrder.map { it.id }.toSet()
    val leftovers = byId.values.filter { it.id !in placed }.sortedBy { it.id }
    return inOrder + leftovers
}

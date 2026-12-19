package dev.sebesta.dastlauncher.data.library

data class ShortcutSnapshot(
    val key: ShortcutKey,
    val wasListed: Boolean,
    val favouriteIndex: Int?,
    val folders: List<FolderMembership>,
    val customLabel: String?,
) {
    data class FolderMembership(
        val folderId: Long,
        val folderName: String,
        val memberIndex: Int,
        val folderFavouriteIndex: Int?,
    )
}

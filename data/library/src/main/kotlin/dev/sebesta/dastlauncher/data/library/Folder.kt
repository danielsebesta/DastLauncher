package dev.sebesta.dastlauncher.data.library

/** A folder on the favourites list. [members] is the user's order, top to bottom, and is never empty. */
data class Folder(
    val id: Long,
    val name: String,
    val members: List<FolderMember>,
)

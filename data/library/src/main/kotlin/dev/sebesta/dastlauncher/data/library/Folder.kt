package dev.sebesta.dastlauncher.data.library

data class Folder(
    val id: Long,
    val name: String,
    val members: List<FolderMember>,
)

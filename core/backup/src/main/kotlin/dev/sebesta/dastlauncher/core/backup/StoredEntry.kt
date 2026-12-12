package dev.sebesta.dastlauncher.core.backup

data class StoredEntry(
    val identity: StoredIdentity,
    val favouriteOrder: Int?,
    val folder: StoredFolderMembership?,
    val customLabel: String?,
    val hiddenLevel: HiddenLevel?,
    val icon: StoredIcon?,
)

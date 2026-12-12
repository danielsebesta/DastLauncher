package dev.sebesta.dastlauncher.data.backup

data class BackupFolder(
    val name: String,
    val order: Int,
    val items: List<AppReference>,
)

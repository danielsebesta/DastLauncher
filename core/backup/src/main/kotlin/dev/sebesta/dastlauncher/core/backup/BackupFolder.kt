package dev.sebesta.dastlauncher.core.backup

data class BackupFolder(
    val name: String,
    val order: Int,
    val items: List<AppReference>,
)

package dev.sebesta.dastlauncher.data.backup

data class IconChoice(
    val app: AppReference,
    val packPackage: String,
    val iconName: String,
    val notation: String? = null,
)

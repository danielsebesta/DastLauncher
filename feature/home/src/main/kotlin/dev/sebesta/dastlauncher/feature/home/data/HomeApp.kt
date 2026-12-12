package dev.sebesta.dastlauncher.feature.home.data

data class HomeApp(
    val key: AppKey,
    val label: String,
    val isFavourite: Boolean = false,
)

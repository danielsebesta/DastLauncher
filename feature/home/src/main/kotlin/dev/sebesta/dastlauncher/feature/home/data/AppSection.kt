package dev.sebesta.dastlauncher.feature.home.data

/** One letter of the app list. [key] is what the rail shows; "#" is the section for everything else. */
data class AppSection(
    val key: String,
    val apps: List<HomeApp>,
)

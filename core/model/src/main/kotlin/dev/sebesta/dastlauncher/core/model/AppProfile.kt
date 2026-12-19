package dev.sebesta.dastlauncher.core.model

data class AppProfile(
    val serial: Long,
    val kind: ProfileKind,
    val isPaused: Boolean,
)

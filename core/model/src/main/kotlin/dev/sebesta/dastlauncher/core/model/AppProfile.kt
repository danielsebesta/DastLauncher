package dev.sebesta.dastlauncher.core.model

/** A personal, work or clone profile. [isPaused] is the system's quiet mode ("work apps paused"). */
data class AppProfile(
    val serial: Long,
    val kind: ProfileKind,
    val isPaused: Boolean,
)

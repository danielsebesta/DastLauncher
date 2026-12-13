package dev.sebesta.dastlauncher.data.notifications.model

/** Identity the caller mapped from a system user. Not a handle that can be written to disk. */
data class ProfileRef(
    val id: String,
    val kind: ProfileKind,
)

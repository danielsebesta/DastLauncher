package dev.sebesta.dastlauncher.data.usage

data class UsageKey(
    val kind: UsageKind,
    val id: String,
    val profile: ProfileKind = ProfileKind.Personal,
)

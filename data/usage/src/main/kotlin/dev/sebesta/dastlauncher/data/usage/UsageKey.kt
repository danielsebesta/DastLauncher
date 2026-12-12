package dev.sebesta.dastlauncher.data.usage

/**
 * Identity of an item whose openings are counted: the component name, shortcut ID, settings key or contact lookup key
 * in [id], together with the kind of profile.
 */
data class UsageKey(
    val kind: UsageKind,
    val id: String,
    val profile: ProfileKind = ProfileKind.Personal,
)

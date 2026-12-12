package dev.sebesta.dastlauncher.data.usage

/** The kind of profile an item belongs to. Usage records never carry a device-specific profile identifier. */
enum class ProfileKind {
    Personal,
    Work,
    Private,
}

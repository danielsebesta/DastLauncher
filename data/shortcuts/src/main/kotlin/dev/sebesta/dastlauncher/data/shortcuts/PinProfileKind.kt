package dev.sebesta.dastlauncher.data.shortcuts

/** The profile an incoming pin request comes from. A clone profile counts as [Work], as the library stores it. */
enum class PinProfileKind {
    Personal,
    Work,
    Private,
}

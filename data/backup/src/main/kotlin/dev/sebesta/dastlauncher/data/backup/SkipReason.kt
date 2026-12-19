package dev.sebesta.dastlauncher.data.backup

enum class SkipReason {
    MISSING_APP,
    MISSING_ICON_PACK,
    MISSING_WORK_PROFILE,

    /** The owning app is there, but it no longer publishes this shortcut id. */
    MISSING_SHORTCUT,
}

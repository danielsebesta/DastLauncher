package dev.sebesta.dastlauncher.feature.search.data

/** Opens the system settings where a Private Space is set up; false when they cannot be opened now. */
internal interface PrivateSpaceSettingsOpener {
    fun open(): Boolean
}

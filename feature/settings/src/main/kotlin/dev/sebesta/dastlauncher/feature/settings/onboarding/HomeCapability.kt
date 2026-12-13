package dev.sebesta.dastlauncher.feature.settings.onboarding

/** What keeps working without the home role, and what the spec replaces until the role is held. */
internal enum class HomeCapability(val availableWithoutHomeRole: Boolean) {
    AppList(true),
    Rail(true),
    Launching(true),
    Favourites(true),
    Folders(true),
    Hiding(true),
    Renaming(true),
    Search(true),
    AppShortcuts(false),
    ShortcutSearch(false),
    PinRequests(false),
    WorkProfileStatus(true),
    WorkProfilePause(false),
    PrivateSpace(false),
    Previews(true),
    MediaControls(true),
    Widgets(true),
    Settings(true),
    Backup(true),
}

internal fun capabilitiesFor(holdsHomeRole: Boolean): List<HomeCapability> = if (holdsHomeRole) {
    HomeCapability.entries
} else {
    HomeCapability.entries.filter { it.availableWithoutHomeRole }
}

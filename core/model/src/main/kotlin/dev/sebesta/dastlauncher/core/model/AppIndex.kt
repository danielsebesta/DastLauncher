package dev.sebesta.dastlauncher.core.model

/**
 * Everything the user can launch, as one consistent value.
 *
 * @property sections personal, work and clone entries in display order; the last section is [AppSection.OTHER] when
 *   present. Private entries are never here.
 * @property profiles every personal, work and clone profile, personal first.
 * @property canPauseProfiles DastLauncher holds the home role, which pausing and locking profiles need.
 * @property privateSpace null on Android 14 and lower, without the home role, or when no private space exists.
 * @property isPrivateSpaceEntryAvailable the device can offer the Private Space search entry (app index rule 55):
 *   Android 15+ with the home role. True even when [privateSpace] is null because no space exists yet, which is
 *   exactly the case [privateSpace] alone cannot tell apart from a locked space.
 */
data class AppIndex(
    val status: AppIndexStatus,
    val sections: List<AppSection>,
    val profiles: List<AppProfile>,
    val canPauseProfiles: Boolean,
    val privateSpace: PrivateSpace?,
    val isPrivateSpaceEntryAvailable: Boolean = false,
) {
    val entries: List<AppEntry> get() = sections.flatMap { it.entries }

    /** The entry with this identity, or null when it is not in the index (not yet loaded, or gone). */
    fun find(id: AppEntryId): AppEntry? = entries.firstOrNull { it.id == id }

    /**
     * Every entry of one package in one profile. Favourites use it when an update renames a package's only launcher
     * activity, so the old identity is gone but the package is still there.
     */
    fun entriesOf(packageName: String, profileSerial: Long): List<AppEntry> =
        entries.filter { it.id.packageName == packageName && it.id.profileSerial == profileSerial }

    companion object {
        val Loading = AppIndex(
            status = AppIndexStatus.Loading,
            sections = emptyList(),
            profiles = emptyList(),
            canPauseProfiles = false,
            privateSpace = null,
        )
    }
}

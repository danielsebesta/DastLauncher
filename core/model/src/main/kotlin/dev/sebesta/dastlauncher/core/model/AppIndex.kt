package dev.sebesta.dastlauncher.core.model

data class AppIndex(
    val status: AppIndexStatus,
    val sections: List<AppSection>,
    val profiles: List<AppProfile>,
    val canPauseProfiles: Boolean,
    val privateSpace: PrivateSpace?,
    val isPrivateSpaceEntryAvailable: Boolean = false,
) {
    val entries: List<AppEntry> get() = sections.flatMap { it.entries }

    fun find(id: AppEntryId): AppEntry? = entries.firstOrNull { it.id == id }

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

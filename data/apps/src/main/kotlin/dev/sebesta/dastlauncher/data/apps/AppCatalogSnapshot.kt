package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import kotlinx.serialization.Serializable

/**
 * Versioned cold-start snapshot of the resolved shared app catalog (personal, work and clone profiles only).
 *
 * **Privacy guard:** Private Space profiles, labels, packages and activities are NEVER persisted to disk.
 * `toString()` prints counts and version only so no entry content reaches logs or failure messages.
 */
@Serializable
internal data class AppCatalogSnapshot(
    val formatVersion: Int = CURRENT_FORMAT_VERSION,
    val localeTags: List<String> = emptyList(),
    val ownPackageName: String = "",
    val profiles: List<SnapshotProfile> = emptyList(),
    val entries: List<SnapshotEntry> = emptyList(),
) {
    fun toAppIndex(isHomeApp: Boolean, supportsPrivateSpace: Boolean): AppIndex {
        val pausedSerials = profiles.filter { it.isPaused }.mapTo(mutableSetOf()) { it.serial }
        val sortedEntries = entries
            .mapIndexed { position, item -> position to item }
            .sortedWith(
                compareBy<Pair<Int, SnapshotEntry>> { it.second.sectionOrder }
                    .thenBy { it.second.normalizedSortKey }
                    .thenBy { it.first },
            )
            .map { (_, item) -> item.toAppEntry(isProfilePaused = item.profileSerial in pausedSerials) }
        val sections = buildList {
            var start = 0
            for (end in 1..sortedEntries.size) {
                if (end == sortedEntries.size || sortedEntries[end].section != sortedEntries[start].section) {
                    add(AppSection(sortedEntries[start].section, sortedEntries.subList(start, end).toList()))
                    start = end
                }
            }
        }
        return AppIndex(
            status = AppIndexStatus.Ready,
            sections = sections,
            profiles = profiles.map { AppProfile(it.serial, it.kind.toDomain(), it.isPaused) },
            canPauseProfiles = isHomeApp,
            privateSpace = null,
            isPrivateSpaceEntryAvailable = supportsPrivateSpace && isHomeApp,
        )
    }

    override fun toString(): String =
        "AppCatalogSnapshot(formatVersion=$formatVersion, profileCount=${profiles.size}, entryCount=${entries.size})"

    companion object {
        const val CURRENT_FORMAT_VERSION = 1

        fun fromIndex(
            index: AppIndex,
            collation: LabelCollation,
            ownPackageName: String,
        ): AppCatalogSnapshot = AppCatalogSnapshot(
            formatVersion = CURRENT_FORMAT_VERSION,
            localeTags = collation.locales.map { it.toLanguageTag() },
            ownPackageName = ownPackageName,
            profiles = index.profiles.mapNotNull { profile ->
                profile.kind.toSnapshot()?.let { kind ->
                    SnapshotProfile(serial = profile.serial, kind = kind, isPaused = profile.isPaused)
                }
            },
            entries = index.sections.flatMap { section ->
                section.entries.mapNotNull { entry ->
                    entry.profileKind.toSnapshot()?.let { kind ->
                        val sortKey = collation.sortKey(entry.label)
                        SnapshotEntry(
                            packageName = entry.id.packageName,
                            activityName = entry.id.activityName,
                            profileSerial = entry.id.profileSerial,
                            profileKind = kind,
                            label = entry.label,
                            systemLabel = entry.systemLabel,
                            normalizedSortKey = collation.normalizedKey(entry.label),
                            sectionOrder = sortKey.sectionOrder,
                            sectionLetter = entry.section,
                            hiddenLevel = entry.hiddenLevel.name,
                            isSuspended = entry.isSuspended,
                            isArchived = entry.isArchived,
                            isSystemApp = entry.isSystemApp,
                            isUpdatedSystemApp = entry.isUpdatedSystemApp,
                            isSelf = entry.isSelf,
                            firstInstallTimeMillis = entry.firstInstallTimeMillis,
                        )
                    }
                }
            },
        )
    }
}

@Serializable
internal data class SnapshotProfile(
    val serial: Long,
    val kind: SnapshotProfileKind,
    val isPaused: Boolean = false,
)

@Serializable
internal enum class SnapshotProfileKind {
    Personal,
    Work,
    Clone,
    ;

    fun toDomain(): ProfileKind = when (this) {
        Personal -> ProfileKind.Personal
        Work -> ProfileKind.Work
        Clone -> ProfileKind.Clone
    }
}

@Serializable
internal data class SnapshotEntry(
    val packageName: String,
    val activityName: String,
    val profileSerial: Long,
    val profileKind: SnapshotProfileKind,
    val label: String,
    val systemLabel: String,
    val normalizedSortKey: String,
    val sectionOrder: Int,
    val sectionLetter: String,
    val hiddenLevel: String = HiddenLevel.Shown.name,
    val isSuspended: Boolean = false,
    val isArchived: Boolean = false,
    val isSystemApp: Boolean = false,
    val isUpdatedSystemApp: Boolean = false,
    val isSelf: Boolean = false,
    val firstInstallTimeMillis: Long = 0L,
) {
    fun toAppEntry(isProfilePaused: Boolean = false): AppEntry = AppEntry(
        id = AppEntryId(packageName, activityName, profileSerial),
        label = label,
        profileKind = profileKind.toDomain(),
        section = sectionLetter,
        systemLabel = systemLabel,
        hiddenLevel = HiddenLevel.entries.firstOrNull { it.name == hiddenLevel } ?: HiddenLevel.Shown,
        isSuspended = isSuspended,
        isArchived = isArchived,
        isProfilePaused = isProfilePaused,
        isNew = false,
        isSystemApp = isSystemApp,
        isUpdatedSystemApp = isUpdatedSystemApp,
        isSelf = isSelf,
        firstInstallTimeMillis = firstInstallTimeMillis,
    )

    override fun toString(): String = "SnapshotEntry(profileKind=$profileKind, section=$sectionLetter)"
}

private fun ProfileKind.toSnapshot(): SnapshotProfileKind? = when (this) {
    ProfileKind.Personal -> SnapshotProfileKind.Personal

    ProfileKind.Work -> SnapshotProfileKind.Work

    ProfileKind.Clone -> SnapshotProfileKind.Clone

    // Privacy guard: Private Space entries must never be written to disk.
    ProfileKind.Private -> null
}

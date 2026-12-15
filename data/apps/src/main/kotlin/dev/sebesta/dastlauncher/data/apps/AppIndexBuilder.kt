package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.AppIndex
import dev.sebesta.dastlauncher.core.model.AppIndexStatus
import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.AppSection
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.PrivateSpace
import dev.sebesta.dastlauncher.core.model.ProfileKind

/** Turns what the system listed into the sorted, sectioned [AppIndex]. A pure function of its inputs. */
internal class AppIndexBuilder(
    private val collation: LabelCollation,
    private val marks: LaunchMarks,
    private val now: Long,
    private val ownPackageName: String,
    private val supportsPrivateSpace: Boolean = false,
) {
    fun build(
        profiles: List<PlatformProfile>,
        activities: Map<Long, List<PlatformActivity>>,
        isHomeApp: Boolean,
        customisation: AppCustomisation = AppCustomisation(),
        hideWhenLocked: Boolean = false,
    ): AppIndex {
        val shared = profiles.filter { it.kind != ProfileKind.Private }.sortedWith(profileOrder)
        // Rule 48: nothing of the private space without Android 15+ and the home role. The platform only
        // reports ProfileKind.Private from API 35; the flag is the same fact, so a fake cannot leak it either.
        val private = profiles.firstOrNull { it.kind == ProfileKind.Private }
            ?.takeIf { isHomeApp && supportsPrivateSpace }
        return AppIndex(
            status = AppIndexStatus.Ready,
            sections = sectionsOf(sorted(shared.flatMap { entriesOf(it, activities, customisation) })),
            profiles = shared.map { AppProfile(it.serial, it.kind, it.isQuietModeEnabled) },
            canPauseProfiles = isHomeApp,
            // Rule 55's entry exists on Android 15+ with the home role, even when no space exists yet.
            isPrivateSpaceEntryAvailable = supportsPrivateSpace && isHomeApp,
            privateSpace = private?.let { profile ->
                PrivateSpace(
                    serial = profile.serial,
                    isLocked = profile.isQuietModeEnabled,
                    // Android 16+ reports the system's own flag. Android 15 leaves it null, and DastLauncher's
                    // own setting (off until settings wires it) fills that gap. Rule 54.
                    isHiddenWhenLocked = profile.isHiddenWhenLocked ?: hideWhenLocked,
                    entries = if (profile.isQuietModeEnabled) {
                        emptyList()
                    } else {
                        sorted(entriesOf(profile, activities, customisation))
                    },
                )
            },
        )
    }

    private fun entriesOf(
        profile: PlatformProfile,
        activities: Map<Long, List<PlatformActivity>>,
        customisation: AppCustomisation,
    ): List<AppEntry> = activities[profile.serial].orEmpty().map { entryOf(profile, it, customisation) }

    private fun entryOf(
        profile: PlatformProfile,
        activity: PlatformActivity,
        customisation: AppCustomisation,
    ): AppEntry {
        val id = AppEntryId(activity.packageName, activity.activityName, profile.serial)
        val systemLabel = displayLabel(activity.label, activity.packageName)
        val isPrivate = profile.kind == ProfileKind.Private
        // A renamed entry sorts and files by its custom label, and search keeps the system label (app index rule 29).
        // A private entry is never renamed or hidden (rule 56), so no stored customisation ever reaches it.
        val label = if (isPrivate) {
            systemLabel
        } else {
            customisation.labelOf(activity.packageName, activity.activityName, profile.kind) ?: systemLabel
        }
        return AppEntry(
            id = id,
            label = label,
            profileKind = profile.kind,
            section = collation.sortKey(label).section,
            systemLabel = systemLabel,
            hiddenLevel = if (isPrivate) {
                HiddenLevel.Shown
            } else {
                customisation.hiddenLevelOf(activity.packageName, activity.activityName, profile.kind)
            },
            isSuspended = activity.isSuspended,
            isArchived = activity.isArchived,
            loadingPercent = activity.loadingProgress.takeIf { it < 1f }?.let { (it * PERCENT).toInt() },
            isProfilePaused = profile.isQuietModeEnabled && !isPrivate,
            isNew = !isPrivate &&
                !isSelfEntry(activity) &&
                isNew(activity.firstInstallTime, marks, marks.launchedInstallTimes[id], now),
            isSystemApp = activity.isSystemApp,
            isUpdatedSystemApp = activity.isUpdatedSystemApp,
            isSelf = isSelfEntry(activity),
            firstInstallTimeMillis = if (isPrivate) 0 else activity.firstInstallTime,
        )
    }

    // DastLauncher's own launcher entry stays in the list like any other app, so settings is always reachable.
    private fun isSelfEntry(activity: PlatformActivity): Boolean = activity.packageName == ownPackageName

    private fun sorted(entries: List<AppEntry>): List<AppEntry> =
        entries.map { it to collation.sortKey(it.label) }.sortedWith(entryOrder).map { it.first }

    private fun sectionsOf(sortedEntries: List<AppEntry>): List<AppSection> {
        val sections = mutableListOf<AppSection>()
        var start = 0
        for (end in 1..sortedEntries.size) {
            if (end == sortedEntries.size || sortedEntries[end].section != sortedEntries[start].section) {
                sections += AppSection(sortedEntries[start].section, sortedEntries.subList(start, end).toList())
                start = end
            }
        }
        return sections
    }

    private companion object {
        const val PERCENT = 100
        val profileOrder = compareBy<PlatformProfile>({ it.kind }, { it.serial })

        // Identical labels: personal before work, then the system label, package and activity, so the order is
        // the same from run to run.
        val entryOrder = compareBy<Pair<AppEntry, SortKey>> { it.second.sectionOrder }
            .thenComparator { a, b -> a.second.collationKey.compareTo(b.second.collationKey) }
            .thenBy { it.first.profileKind }
            .thenBy { it.first.id.profileSerial }
            .thenBy { it.first.label }
            .thenBy { it.first.id.packageName }
            .thenBy { it.first.id.activityName }
    }
}

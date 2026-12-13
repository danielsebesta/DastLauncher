package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind

/** What the last snapshot and the events since then say: the profiles and, per profile serial, their activities. */
internal data class IndexState(
    val profiles: List<PlatformProfile> = emptyList(),
    val activities: Map<Long, List<PlatformActivity>> = emptyMap(),
) {
    fun profile(serial: Long): PlatformProfile? = profiles.firstOrNull { it.serial == serial }

    fun activitiesOf(serial: Long): List<PlatformActivity> = activities[serial].orEmpty()

    fun activity(id: AppEntryId): PlatformActivity? =
        activitiesOf(id.profileSerial).firstOrNull {
            it.packageName == id.packageName &&
                it.activityName == id.activityName
        }

    fun withActivities(serial: Long, list: List<PlatformActivity>) = copy(activities = activities + (serial to list))

    fun withLoadingProgress(serial: Long, packageName: String, progress: Float) =
        withActivities(
            serial,
            activitiesOf(serial).map { if (it.packageName == packageName) it.copy(loadingProgress = progress) else it },
        )

    /** Nothing of the private profile may stay in memory once the home role is gone. */
    fun withoutPrivateProfile(): IndexState {
        val serials = profiles.filter { it.kind == ProfileKind.Private }.map { it.serial }.toSet()
        return IndexState(profiles.filter { it.serial !in serials }, activities - serials)
    }

    /**
     * The profile locked or went unavailable: its entries leave at once, and the profile stays so that it can be
     * unlocked again. App index spec rule 64 requires the entries to be gone before any snapshot can confirm it.
     */
    fun withLockedProfile(serial: Long): IndexState =
        IndexState(
            profiles = profiles.map { if (it.serial == serial) it.copy(isQuietModeEnabled = true) else it },
            activities = activities - serial,
        )

    /** When the first "New" tag among the shared profiles runs out, or null when none is showing. */
    fun nextNewTagExpiry(marks: LaunchMarks, now: Long): Long? =
        profiles.filter { it.kind != ProfileKind.Private }
            .flatMap { profile ->
                activitiesOf(profile.serial).filter { activity ->
                    val id = AppEntryId(activity.packageName, activity.activityName, profile.serial)
                    isNew(activity.firstInstallTime, marks, marks.launchedInstallTimes[id], now)
                }
            }
            .minOfOrNull { it.firstInstallTime + NEW_TAG_DURATION_MS }

    /** Profile kinds and per-profile counts only: no activity label or package of any profile ever prints. */
    override fun toString(): String =
        "IndexState(profiles=${profiles.map { "${it.kind}(${it.serial},${it.isQuietModeEnabled})" }}, " +
            "activityCounts=${activities.mapValues { it.value.size }})"
}

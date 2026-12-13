package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.ProfileKind

/**
 * Reads the system for the index. Calls block, so the index runs them off the main thread. A read that cannot give a
 * trustworthy answer throws, and the caller keeps what it had.
 */
internal class SnapshotReader(private val platform: AppPlatform) {
    class Snapshot(val collation: LabelCollation, val state: IndexState)

    /** Every profile and its activities. Fails when the personal profile is missing or lists no apps. */
    fun readAll(previous: IndexState, isHomeApp: Boolean, collation: LabelCollation?): Snapshot {
        val locales = platform.locales()
        // Without the home role nothing of the private profile is read, not even its existence.
        val listed = platform.profiles().filter { it.kind != ProfileKind.Private || isHomeApp }
        check(listed.any { it.kind == ProfileKind.Personal }) { "The personal profile is missing" }
        return Snapshot(
            collation = collation?.takeIf { it.locales == locales } ?: LabelCollation(locales),
            state = IndexState(listed, listed.associate { it.serial to activitiesOf(it, previous) }),
        )
    }

    /** The activities of one profile after these packages were read again. Throws when the system cannot be read. */
    fun readPackages(
        profile: PlatformProfile,
        packageNames: List<String>,
        current: List<PlatformActivity>,
    ): List<PlatformActivity> {
        // A locked private space gives nothing back, whatever it listed before (app index rules 50 and 64).
        if (profile.kind == ProfileKind.Private && profile.isQuietModeEnabled) return emptyList()
        return current.filterNot { it.packageName in packageNames } + packageNames.flatMap { packageName ->
            val listed = platform.activities(profile.serial, packageName)
            // A paused profile may list nothing; its apps stay where they are, shown as paused.
            if (listed.isEmpty() && profile.isQuietModeEnabled) {
                current.filter { it.packageName == packageName }
            } else {
                listed
            }
        }
    }

    private fun activitiesOf(profile: PlatformProfile, previous: IndexState): List<PlatformActivity> {
        // A locked private space is not asked, and what it listed before is forgotten.
        if (profile.kind == ProfileKind.Private && profile.isQuietModeEnabled) return emptyList()
        val before = previous.activitiesOf(profile.serial)
        val listed = if (profile.kind == ProfileKind.Personal) {
            platform.activities(profile.serial).also { check(it.isNotEmpty()) { "The personal profile lists no apps" } }
        } else {
            attempt { platform.activities(profile.serial) } ?: return before
        }
        return if (listed.isEmpty() && profile.isQuietModeEnabled) before else listed
    }
}

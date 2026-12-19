package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.ProfileKind

internal class SnapshotReader(private val platform: AppPlatform) {
    class Snapshot(val collation: LabelCollation, val state: IndexState)

    fun readAll(previous: IndexState, isHomeApp: Boolean, collation: LabelCollation?): Snapshot {
        val locales = platform.locales()
        val listed = platform.profiles().filter { it.kind != ProfileKind.Private || isHomeApp }
        check(listed.any { it.kind == ProfileKind.Personal }) { "The personal profile is missing" }
        return Snapshot(
            collation = collation?.takeIf { it.locales == locales } ?: LabelCollation(locales),
            state = IndexState(listed, listed.associate { it.serial to activitiesOf(it, previous) }),
        )
    }

    fun readPackages(
        profile: PlatformProfile,
        packageNames: List<String>,
        current: List<PlatformActivity>,
    ): List<PlatformActivity> {
        if (profile.kind == ProfileKind.Private && profile.isQuietModeEnabled) return emptyList()
        return current.filterNot { it.packageName in packageNames } + packageNames.flatMap { packageName ->
            val listed = platform.activities(profile.serial, packageName)
            if (listed.isEmpty() && profile.isQuietModeEnabled) {
                current.filter { it.packageName == packageName }
            } else {
                listed
            }
        }
    }

    private fun activitiesOf(profile: PlatformProfile, previous: IndexState): List<PlatformActivity> {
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

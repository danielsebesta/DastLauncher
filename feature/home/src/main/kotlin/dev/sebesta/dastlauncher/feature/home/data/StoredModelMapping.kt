package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.apps.storedProfile
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind

internal fun AppKey.toModeEntry(): ModeEntry =
    ModeEntry(packageName = packageName, activityName = activityClass, profileKind = profile.toModelProfile())

internal fun ModeEntry.toAppKey(): AppKey =
    AppKey(packageName = packageName, activityClass = activityName, profile = profileKind.storedProfile())

internal fun StoredProfileKind.toModelProfile(): ProfileKind = when (this) {
    StoredProfileKind.Personal -> ProfileKind.Personal
    StoredProfileKind.Work -> ProfileKind.Work
    StoredProfileKind.Private -> ProfileKind.Private
}

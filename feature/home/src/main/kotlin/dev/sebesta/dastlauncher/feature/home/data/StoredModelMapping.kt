package dev.sebesta.dastlauncher.feature.home.data

import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ModeEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.HiddenLevel as StoredHiddenLevel
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind

/*
 * Mapping between the library store's types and the model's, shared by undo capture and restore. Fail-closed:
 * a stored Private entry stays Private in the model, and a clone is stored as work.
 */

internal fun AppKey.toModeEntry(): ModeEntry =
    ModeEntry(packageName = packageName, activityName = activityClass, profileKind = profile.toModelProfile())

internal fun ModeEntry.toAppKey(): AppKey =
    AppKey(packageName = packageName, activityClass = activityName, profile = profileKind.toStoredProfile())

internal fun StoredProfileKind.toModelProfile(): ProfileKind = when (this) {
    StoredProfileKind.Personal -> ProfileKind.Personal
    StoredProfileKind.Work -> ProfileKind.Work
    StoredProfileKind.Private -> ProfileKind.Private
}

internal fun ProfileKind.toStoredProfile(): StoredProfileKind = when (this) {
    ProfileKind.Personal -> StoredProfileKind.Personal
    ProfileKind.Work, ProfileKind.Clone -> StoredProfileKind.Work
    ProfileKind.Private -> StoredProfileKind.Private
}

internal fun HiddenLevel.toStoredLevel(): StoredHiddenLevel = when (this) {
    HiddenLevel.Shown -> StoredHiddenLevel.Shown
    HiddenLevel.SearchOnly -> StoredHiddenLevel.SearchOnly
    HiddenLevel.Never -> StoredHiddenLevel.Never
}

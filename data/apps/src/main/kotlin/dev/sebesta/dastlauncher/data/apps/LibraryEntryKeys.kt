package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind

fun AppEntry.libraryKey(): AppKey = AppKey(
    packageName = id.packageName,
    activityClass = id.activityName,
    profile = profileKind.storedProfile(),
)

fun AppEntry.hasLibraryKey(key: AppKey): Boolean = libraryKey() == key

fun ProfileKind.storedProfile(): StoredProfileKind = when (this) {
    ProfileKind.Personal -> StoredProfileKind.Personal
    ProfileKind.Work, ProfileKind.Clone -> StoredProfileKind.Work
    ProfileKind.Private -> StoredProfileKind.Private
}

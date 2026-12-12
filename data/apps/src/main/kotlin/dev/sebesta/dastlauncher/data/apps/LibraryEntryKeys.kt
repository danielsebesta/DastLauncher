package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.HiddenLevel
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.HiddenLevel as StoredHiddenLevel
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind

/**
 * The key `:data:library` stores this entry under, for its favourites, its name and its hidden level. A clone profile
 * is stored as work, as the library documents, so two clones of one package share a key.
 */
fun AppEntry.libraryKey(): AppKey = AppKey(
    packageName = id.packageName,
    activityClass = id.activityName,
    profile = profileKind.storedProfile(),
)

/** Whether this entry is the one [key] names, including after an update renamed its launcher activity. */
fun AppEntry.hasLibraryKey(key: AppKey): Boolean = libraryKey() == key

/** The profile kind the library stores. It refuses [ProfileKind.Private], which never reaches it in the first place. */
fun ProfileKind.storedProfile(): StoredProfileKind = when (this) {
    ProfileKind.Personal -> StoredProfileKind.Personal
    ProfileKind.Work, ProfileKind.Clone -> StoredProfileKind.Work
    ProfileKind.Private -> StoredProfileKind.Private
}

/** The hidden level the library stores for this one. */
fun HiddenLevel.storedLevel(): StoredHiddenLevel = when (this) {
    HiddenLevel.Shown -> StoredHiddenLevel.Shown
    HiddenLevel.SearchOnly -> StoredHiddenLevel.SearchOnly
    HiddenLevel.Never -> StoredHiddenLevel.Never
}

/** The hidden level the index shows for this stored one. */
fun StoredHiddenLevel.modelLevel(): HiddenLevel = when (this) {
    StoredHiddenLevel.Shown -> HiddenLevel.Shown
    StoredHiddenLevel.SearchOnly -> HiddenLevel.SearchOnly
    StoredHiddenLevel.Never -> HiddenLevel.Never
}

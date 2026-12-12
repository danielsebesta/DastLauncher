package dev.sebesta.dastlauncher.data.apps

import dev.sebesta.dastlauncher.core.model.AppEntryId
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.ProfileKind as LibraryProfileKind

/** The launch-history key for [id] in a profile of [kind], or null for the private profile, which is never recorded. */
internal fun launchHistoryKey(id: AppEntryId, kind: ProfileKind): AppKey? =
    kind.toLibraryProfileKind()?.let { profile ->
        AppKey(packageName = id.packageName, activityClass = id.activityName, profile = profile)
    }

internal fun ProfileKind.toLibraryProfileKind(): LibraryProfileKind? = when (this) {
    ProfileKind.Personal -> LibraryProfileKind.Personal
    ProfileKind.Work, ProfileKind.Clone -> LibraryProfileKind.Work
    ProfileKind.Private -> null
}

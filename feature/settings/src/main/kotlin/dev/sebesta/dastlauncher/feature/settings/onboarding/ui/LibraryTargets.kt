package dev.sebesta.dastlauncher.feature.settings.onboarding.ui

import dev.sebesta.dastlauncher.core.model.AppEntry
import dev.sebesta.dastlauncher.core.model.ProfileKind
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.library.LibraryTarget
import dev.sebesta.dastlauncher.data.library.ProfileKind as StoredProfileKind

/**
 * The entry as the favourites store keys it. A clone profile is stored as work, and a private app is refused: the
 * store never keeps anything about Private Space.
 */
internal fun AppEntry.toLibraryTarget(): LibraryTarget.App? = LibraryTarget.App(
    AppKey(
        packageName = id.packageName,
        activityClass = id.activityName,
        profile = profileKind.toStoredKind() ?: return null,
    ),
)

private fun ProfileKind.toStoredKind(): StoredProfileKind? = when (this) {
    ProfileKind.Personal -> StoredProfileKind.Personal
    ProfileKind.Work, ProfileKind.Clone -> StoredProfileKind.Work
    ProfileKind.Private -> null
}

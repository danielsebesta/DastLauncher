package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.AppReference
import dev.sebesta.dastlauncher.data.backup.ProfileKind
import dev.sebesta.dastlauncher.data.backup.StoredIdentity
import dev.sebesta.dastlauncher.data.backup.StoredProfile

internal fun StoredIdentity.publicKind(): ProfileKind? = profile.publicKind()

internal fun StoredIdentity.toApp(kind: ProfileKind): AppReference = AppReference(packageName, activityName, kind)

internal fun StoredProfile.publicKind(): ProfileKind? = when (this) {
    StoredProfile.PERSONAL -> ProfileKind.PERSONAL

    StoredProfile.WORK -> ProfileKind.WORK

    // Dropped rather than written as personal, which would publish a Private Space app.
    StoredProfile.PRIVATE -> null
}

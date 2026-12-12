package dev.sebesta.dastlauncher.core.backup.internal

import dev.sebesta.dastlauncher.core.backup.AppReference
import dev.sebesta.dastlauncher.core.backup.ProfileKind
import dev.sebesta.dastlauncher.core.backup.StoredIdentity
import dev.sebesta.dastlauncher.core.backup.StoredProfile

internal fun StoredIdentity.publicKind(): ProfileKind? = profile.publicKind()

internal fun StoredIdentity.toApp(kind: ProfileKind): AppReference = AppReference(packageName, activityName, kind)

internal fun StoredProfile.publicKind(): ProfileKind? = when (this) {
    StoredProfile.PERSONAL -> ProfileKind.PERSONAL

    StoredProfile.WORK -> ProfileKind.WORK

    // Dropped rather than written as personal, which would publish a Private Space app.
    StoredProfile.PRIVATE -> null
}

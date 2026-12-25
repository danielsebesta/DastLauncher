package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.data.backup.AppReference
import dev.sebesta.dastlauncher.data.library.AppKey
import dev.sebesta.dastlauncher.data.backup.ProfileKind as BackupProfileKind
import dev.sebesta.dastlauncher.data.library.ProfileKind as LibraryProfileKind

internal fun AppReference.toLibraryKey(): AppKey = AppKey(
    packageName = packageName,
    activityClass = activityName,
    profile = when (profileKind) {
        BackupProfileKind.PERSONAL -> LibraryProfileKind.Personal
        BackupProfileKind.WORK -> LibraryProfileKind.Work
    },
)

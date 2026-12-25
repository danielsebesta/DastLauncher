package dev.sebesta.dastlauncher.feature.settings.backup

import dev.sebesta.dastlauncher.core.model.AppProfile
import dev.sebesta.dastlauncher.core.model.ProfileKind as ModelProfileKind
import dev.sebesta.dastlauncher.data.backup.ProfileKind as BackupProfileKind

internal fun serialOfKind(kind: BackupProfileKind, profiles: List<AppProfile>): Long? {
    val wanted = when (kind) {
        BackupProfileKind.PERSONAL -> listOf(ModelProfileKind.Personal)
        BackupProfileKind.WORK -> listOf(ModelProfileKind.Work, ModelProfileKind.Clone)
    }
    return wanted.firstNotNullOfOrNull { wantedKind ->
        profiles.firstOrNull { profile -> profile.kind == wantedKind }?.serial
    }
}

internal fun kindOfSerial(serial: Long, profiles: List<AppProfile>): BackupProfileKind? =
    when (profiles.firstOrNull { it.serial == serial }?.kind) {
        ModelProfileKind.Personal -> BackupProfileKind.PERSONAL
        ModelProfileKind.Work -> BackupProfileKind.WORK
        ModelProfileKind.Clone -> BackupProfileKind.WORK.takeIf { serialOfKind(it, profiles) == serial }
        ModelProfileKind.Private, null -> null
    }

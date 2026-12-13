package dev.sebesta.dastlauncher.feature.settings.backup

/**
 * Keeps the copy of the state before an import (settings spec rule 59), which the "Undo last import" action
 * restores from. The applier writes it before it writes any store; a later import overwrites it.
 */
internal interface BackupUndoCopyStore {
    /** Replaces the kept copy with [bytes]: the backup document of the state the import is about to replace. */
    suspend fun save(bytes: ByteArray)
}

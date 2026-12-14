package dev.sebesta.dastlauncher.data.backup

/** The file carried an encryption header but could not be opened; see [reason]. */
data class EncryptedBackupRefused(val reason: EncryptedBackupRefusal) : EncryptedBackupRead

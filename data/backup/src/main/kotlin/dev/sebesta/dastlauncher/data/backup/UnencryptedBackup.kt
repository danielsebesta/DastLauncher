package dev.sebesta.dastlauncher.data.backup

/**
 * The file has no encryption header, so [bytes] are already the plaintext backup document and the caller
 * can feed them straight to [BackupCodec.parse].
 */
data class UnencryptedBackup(val bytes: ByteArray) : EncryptedBackupRead

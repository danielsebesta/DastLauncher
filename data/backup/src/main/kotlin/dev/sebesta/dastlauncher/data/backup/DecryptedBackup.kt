package dev.sebesta.dastlauncher.data.backup

/** The file was encrypted and [bytes] are the recovered plaintext backup document. */
data class DecryptedBackup(val bytes: ByteArray) : EncryptedBackupRead

package dev.sebesta.dastlauncher.data.backup

data class UnencryptedBackup(val bytes: ByteArray) : EncryptedBackupRead

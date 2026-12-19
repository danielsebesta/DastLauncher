package dev.sebesta.dastlauncher.data.backup

import dev.sebesta.dastlauncher.data.backup.internal.decryptBackup
import dev.sebesta.dastlauncher.data.backup.internal.encryptBackup
import dev.sebesta.dastlauncher.data.backup.internal.isEncryptedBackup

object EncryptedBackupCodec {
    const val FORMAT_VERSION: Int = 1
    const val DEFAULT_ITERATIONS: Int = 600_000
    const val HEADER_BYTES: Int = 41

    fun encrypt(plaintext: ByteArray, password: CharArray): ByteArray =
        encryptBackup(plaintext, password, DEFAULT_ITERATIONS)

    fun decrypt(bytes: ByteArray, password: CharArray): EncryptedBackupRead = decryptBackup(bytes, password)

    fun isEncrypted(bytes: ByteArray): Boolean = isEncryptedBackup(bytes)
}

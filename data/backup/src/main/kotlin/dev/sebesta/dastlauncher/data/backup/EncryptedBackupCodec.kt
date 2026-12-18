package dev.sebesta.dastlauncher.data.backup

import dev.sebesta.dastlauncher.data.backup.internal.decryptBackup
import dev.sebesta.dastlauncher.data.backup.internal.encryptBackup
import dev.sebesta.dastlauncher.data.backup.internal.isEncryptedBackup

/**
 * Optional password protection for the backup file, as pure JVM code (PBKDF2WithHmacSHA256 + AES-256-GCM,
 * javax.crypto only). The encrypted file is the versioned header followed by the ciphertext; the header is
 * authenticated as AAD, so tampering with the KDF parameters is detected.
 *
 * Wiring left for the settings lane: on export, write
 * `EncryptedBackupCodec.encrypt(BackupCodec.serialise(document).encodeToByteArray(), password)` when the
 * user set a password, and keep the plaintext path otherwise. On import, read the file bytes and call
 * [decrypt]: an [UnencryptedBackup] result goes straight to `BackupCodec.parse`, a [DecryptedBackup]
 * result feeds its `bytes` to `BackupCodec.parse`, and an [EncryptedBackupRefused] result maps its
 * [EncryptedBackupRefusal] to a string resource. [isEncrypted] lets the import flow ask for a password
 * before attempting a decrypt. Callers own the [CharArray] password and should clear it after use; the
 * codec never logs or prints it.
 */
object EncryptedBackupCodec {
    const val FORMAT_VERSION: Int = 1
    const val DEFAULT_ITERATIONS: Int = 600_000
    const val HEADER_BYTES: Int = 41

    fun encrypt(plaintext: ByteArray, password: CharArray): ByteArray =
        encryptBackup(plaintext, password, DEFAULT_ITERATIONS)

    fun decrypt(bytes: ByteArray, password: CharArray): EncryptedBackupRead = decryptBackup(bytes, password)

    fun isEncrypted(bytes: ByteArray): Boolean = isEncryptedBackup(bytes)
}

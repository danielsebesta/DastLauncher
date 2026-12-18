package dev.sebesta.dastlauncher.data.backup.internal

import dev.sebesta.dastlauncher.data.backup.BackupCodec
import dev.sebesta.dastlauncher.data.backup.DecryptedBackup
import dev.sebesta.dastlauncher.data.backup.EncryptedBackupRead
import dev.sebesta.dastlauncher.data.backup.EncryptedBackupRefusal
import dev.sebesta.dastlauncher.data.backup.EncryptedBackupRefused
import dev.sebesta.dastlauncher.data.backup.UnencryptedBackup
import java.nio.ByteBuffer
import java.security.GeneralSecurityException
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

internal const val ENCRYPTED_FORMAT_VERSION: Int = 1
internal const val DEFAULT_KDF_ITERATIONS: Int = 600_000

// A crafted header must not turn one password attempt into minutes of CPU, and a file written with a
// trivial iteration count must not be accepted as if it were protected.
internal const val MIN_KDF_ITERATIONS: Int = 100_000
internal const val MAX_KDF_ITERATIONS: Int = 2_000_000
internal const val SALT_BYTES: Int = 16
internal const val NONCE_BYTES: Int = 12
internal const val KEY_BITS: Int = 256
internal const val ENCRYPTED_HEADER_BYTES: Int = 41

private const val KDF_ALGORITHM: String = "PBKDF2WithHmacSHA256"
private const val TRANSFORMATION: String = "AES/GCM/NoPadding"
private const val GCM_TAG_BITS: Int = 128
private const val GCM_TAG_BYTES: Int = GCM_TAG_BITS / 8
private const val INT_BYTES: Int = 4
private const val BYTE_MASK: Int = 0xFF
private const val ZERO: Byte = 0
private val NULL_CHAR: Char = Char.MIN_VALUE

private const val VERSION_OFFSET: Int = 8
private const val ITERATIONS_OFFSET: Int = 9
private const val SALT_OFFSET: Int = 13
private const val NONCE_OFFSET: Int = SALT_OFFSET + SALT_BYTES

private val MAGIC: ByteArray = "DLBKENC!".encodeToByteArray()
private val RANDOM: SecureRandom = SecureRandom()

internal fun encryptBackup(plaintext: ByteArray, password: CharArray, iterations: Int): ByteArray {
    require(password.isNotEmpty()) { "A backup password must not be empty" }
    require(iterations in MIN_KDF_ITERATIONS..MAX_KDF_ITERATIONS) { "KDF iterations out of range" }
    val salt = ByteArray(SALT_BYTES).also(RANDOM::nextBytes)
    val nonce = ByteArray(NONCE_BYTES).also(RANDOM::nextBytes)
    val header = headerBytes(iterations, salt, nonce)
    val key = deriveKey(password, salt, iterations)
    return try {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(GCM_TAG_BITS, nonce))
        cipher.updateAAD(header)
        header + cipher.doFinal(plaintext)
    } finally {
        key.fill(ZERO)
    }
}

@Suppress("SwallowedException")
internal fun decryptBackup(bytes: ByteArray, password: CharArray): EncryptedBackupRead {
    if (!isEncryptedBackup(bytes)) return UnencryptedBackup(bytes)
    if (password.isEmpty()) return EncryptedBackupRefused(EncryptedBackupRefusal.DECRYPTION_FAILED)
    val refusal = headerRefusal(bytes)
    if (refusal != null) return EncryptedBackupRefused(refusal)
    val header = bytes.copyOfRange(0, ENCRYPTED_HEADER_BYTES)
    val salt = header.copyOfRange(SALT_OFFSET, SALT_OFFSET + SALT_BYTES)
    val nonce = header.copyOfRange(NONCE_OFFSET, NONCE_OFFSET + NONCE_BYTES)
    val body = bytes.copyOfRange(ENCRYPTED_HEADER_BYTES, bytes.size)
    val key = deriveKey(password, salt, iterationsOf(bytes))
    return try {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(GCM_TAG_BITS, nonce))
        cipher.updateAAD(header)
        DecryptedBackup(cipher.doFinal(body))
    } catch (error: GeneralSecurityException) {
        EncryptedBackupRefused(EncryptedBackupRefusal.DECRYPTION_FAILED)
    } finally {
        key.fill(ZERO)
    }
}

internal fun isEncryptedBackup(bytes: ByteArray): Boolean {
    if (bytes.size < MAGIC.size) return false
    return MAGIC.indices.all { bytes[it] == MAGIC[it] }
}

private fun headerRefusal(bytes: ByteArray): EncryptedBackupRefusal? = when {
    bytes.size < ENCRYPTED_HEADER_BYTES -> EncryptedBackupRefusal.MALFORMED

    versionOf(bytes) != ENCRYPTED_FORMAT_VERSION -> EncryptedBackupRefusal.UNSUPPORTED_VERSION

    iterationsOf(bytes) !in MIN_KDF_ITERATIONS..MAX_KDF_ITERATIONS -> EncryptedBackupRefusal.MALFORMED

    bytes.size - ENCRYPTED_HEADER_BYTES < GCM_TAG_BYTES -> EncryptedBackupRefusal.MALFORMED

    // Refuse before the KDF runs: no plaintext over the document ceiling can be a valid backup.
    bytes.size > BackupCodec.MAX_DOCUMENT_BYTES + ENCRYPTED_HEADER_BYTES + GCM_TAG_BYTES ->
        EncryptedBackupRefusal.MALFORMED

    else -> null
}

private fun versionOf(bytes: ByteArray): Int = bytes[VERSION_OFFSET].toInt() and BYTE_MASK

private fun iterationsOf(bytes: ByteArray): Int =
    ByteBuffer.wrap(bytes, ITERATIONS_OFFSET, INT_BYTES).int

private fun headerBytes(iterations: Int, salt: ByteArray, nonce: ByteArray): ByteArray {
    val buffer = ByteBuffer.allocate(ENCRYPTED_HEADER_BYTES)
    buffer.put(MAGIC)
    buffer.put(ENCRYPTED_FORMAT_VERSION.toByte())
    buffer.putInt(iterations)
    buffer.put(salt)
    buffer.put(nonce)
    return buffer.array()
}

private fun deriveKey(password: CharArray, salt: ByteArray, iterations: Int): ByteArray {
    val passwordCopy = password.copyOf()
    return try {
        val spec = PBEKeySpec(passwordCopy, salt, iterations, KEY_BITS)
        try {
            val encoded = SecretKeyFactory.getInstance(KDF_ALGORITHM).generateSecret(spec).encoded
            try {
                encoded.copyOf()
            } finally {
                encoded.fill(ZERO)
            }
        } finally {
            spec.clearPassword()
        }
    } finally {
        passwordCopy.fill(NULL_CHAR)
    }
}

package dev.sebesta.dastlauncher.data.backup

import dev.sebesta.dastlauncher.data.backup.internal.ENCRYPTED_HEADER_BYTES
import dev.sebesta.dastlauncher.data.backup.internal.encryptBackup
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class EncryptedBackupCodecTest {
    private val password = "correct horse battery".toCharArray()
    private val plaintext = """{"formatName":"dastlauncher-backup","formatVersion":1}""".encodeToByteArray()

    @Test
    fun roundTrip() {
        val read = EncryptedBackupCodec.decrypt(encryptFast(), password)

        assertTrue(read is DecryptedBackup)
        assertArrayEquals(plaintext, (read as DecryptedBackup).bytes)
    }

    @Test
    fun roundTripWithThePublicDefaults() {
        val encrypted = EncryptedBackupCodec.encrypt(plaintext, password)

        assertTrue(EncryptedBackupCodec.isEncrypted(encrypted))
        val read = EncryptedBackupCodec.decrypt(encrypted, password)
        assertTrue(read is DecryptedBackup)
        assertArrayEquals(plaintext, (read as DecryptedBackup).bytes)
    }

    @Test
    fun defaultIterationsMeetTheFloor() {
        assertTrue(EncryptedBackupCodec.DEFAULT_ITERATIONS >= 210_000)
    }

    @Test
    fun wrongPasswordFailsWithoutLeakingPlaintext() {
        val read = EncryptedBackupCodec.decrypt(encryptFast(), "wrong".toCharArray())

        assertEquals(EncryptedBackupRefusal.DECRYPTION_FAILED, refusalOf(read))
    }

    @Test
    fun tamperedCiphertextFails() {
        val encrypted = encryptFast()
        encrypted[encrypted.lastIndex] = (encrypted.last() + 1).toByte()

        assertEquals(
            EncryptedBackupRefusal.DECRYPTION_FAILED,
            refusalOf(EncryptedBackupCodec.decrypt(encrypted, password)),
        )
    }

    @Test
    fun tamperedHeaderFails() {
        val encrypted = encryptFast()
        encrypted[SALT_OFFSET_IN_TEST] = (encrypted[SALT_OFFSET_IN_TEST] + 1).toByte()

        assertEquals(
            EncryptedBackupRefusal.DECRYPTION_FAILED,
            refusalOf(EncryptedBackupCodec.decrypt(encrypted, password)),
        )
    }

    @Test
    fun truncatedFileIsRefused() {
        val encrypted = encryptFast()

        assertEquals(
            EncryptedBackupRefusal.MALFORMED,
            refusalOf(EncryptedBackupCodec.decrypt(encrypted.copyOf(HEADER_ONLY_LENGTH), password)),
        )
        assertEquals(
            EncryptedBackupRefusal.MALFORMED,
            refusalOf(
                EncryptedBackupCodec.decrypt(
                    encrypted.copyOf(ENCRYPTED_HEADER_BYTES + TAG_BYTES_SHORT),
                    password,
                ),
            ),
        )
        assertEquals(
            EncryptedBackupRefusal.DECRYPTION_FAILED,
            refusalOf(EncryptedBackupCodec.decrypt(encrypted.copyOf(encrypted.size - 1), password)),
        )
    }

    @Test
    fun plaintextFilePassesThrough() {
        assertFalse(EncryptedBackupCodec.isEncrypted(plaintext))

        val read = EncryptedBackupCodec.decrypt(plaintext, password)

        assertTrue(read is UnencryptedBackup)
        assertArrayEquals(plaintext, (read as UnencryptedBackup).bytes)
    }

    @Test
    fun partialMagicIsStillPlaintext() {
        val almost = "DLBKENC".encodeToByteArray()

        assertFalse(EncryptedBackupCodec.isEncrypted(almost))
        assertTrue(EncryptedBackupCodec.decrypt(almost, password) is UnencryptedBackup)
    }

    @Test
    fun unsupportedVersionIsRefused() {
        val encrypted = encryptFast()
        encrypted[VERSION_BYTE] = NEWER_VERSION

        assertEquals(
            EncryptedBackupRefusal.UNSUPPORTED_VERSION,
            refusalOf(EncryptedBackupCodec.decrypt(encrypted, password)),
        )
    }

    @Test
    fun twoEncryptionsOfTheSameInputUseFreshNonces() {
        val first = encryptFast()
        val second = encryptFast()

        assertFalse(first.contentEquals(second))
        assertFalse(nonceOf(first).contentEquals(nonceOf(second)))
    }

    @Test
    fun emptyPasswordDecryptIsARefusalNotACrash() {
        assertEquals(
            EncryptedBackupRefusal.DECRYPTION_FAILED,
            refusalOf(EncryptedBackupCodec.decrypt(encryptFast(), CharArray(0))),
        )
    }

    @Test
    fun absurdIterationCountsAreRefusedBeforeDeriving() {
        val forged = encryptFast()
        // Header layout: magic(8) version(1) iterations(4, big-endian) salt(16) nonce(12).
        forged[9] = 0x7F
        forged[10] = 0xFF.toByte()
        forged[11] = 0xFF.toByte()
        forged[12] = 0xFF.toByte()

        assertEquals(
            EncryptedBackupRefusal.MALFORMED,
            refusalOf(EncryptedBackupCodec.decrypt(forged, password)),
        )
    }

    @Test
    fun emptyPasswordIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            EncryptedBackupCodec.encrypt(plaintext, CharArray(0))
        }
    }

    private fun encryptFast(): ByteArray = encryptBackup(plaintext, password, FAST_ITERATIONS)

    private fun nonceOf(encrypted: ByteArray): ByteArray =
        encrypted.copyOfRange(NONCE_START, NONCE_START + NONCE_LENGTH)

    private fun refusalOf(read: EncryptedBackupRead): EncryptedBackupRefusal? =
        (read as? EncryptedBackupRefused)?.reason

    private companion object {
        const val FAST_ITERATIONS: Int = 100_000
        const val HEADER_ONLY_LENGTH: Int = ENCRYPTED_HEADER_BYTES / 2
        const val TAG_BYTES_SHORT: Int = 8
        const val SALT_OFFSET_IN_TEST: Int = 20
        const val VERSION_BYTE: Int = 8
        const val NEWER_VERSION: Byte = 2
        const val NONCE_LENGTH: Int = 12
        const val NONCE_START: Int = ENCRYPTED_HEADER_BYTES - NONCE_LENGTH
    }
}

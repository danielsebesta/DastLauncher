package dev.sebesta.dastlauncher.data.backup

enum class EncryptedBackupRefusal {
    MALFORMED,

    UNSUPPORTED_VERSION,

    DECRYPTION_FAILED,
}

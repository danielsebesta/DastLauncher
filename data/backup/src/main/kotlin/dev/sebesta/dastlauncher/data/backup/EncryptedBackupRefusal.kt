package dev.sebesta.dastlauncher.data.backup

/** Why an encrypted backup file could not be opened. */
enum class EncryptedBackupRefusal {
    /** The header is ours but damaged, or too short to hold the salt, nonce and tag. */
    MALFORMED,

    /** The header version is not one this build can open. */
    UNSUPPORTED_VERSION,

    /** Wrong password or tampered data; AES-GCM authentication cannot tell them apart. */
    DECRYPTION_FAILED,
}

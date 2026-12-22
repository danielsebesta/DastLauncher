package dev.sebesta.dastlauncher.feature.settings.backup

internal object NiagaraBackup {
    private val signature = "nlb".encodeToByteArray()

    fun isOne(bytes: ByteArray): Boolean =
        bytes.size > signature.size && signature.indices.all { bytes[it] == signature[it] }
}

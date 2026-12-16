package dev.sebesta.dastlauncher.data.icons

import java.util.concurrent.atomic.AtomicReference
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Shared privacy guard telling [IconDiskCache], [IconPipeline] and [PlatformAppIconLoader] which profile serial is
 * the Private Space. Icons of a private profile must never be written to or read from disk.
 */
@Singleton
internal class PrivateProfileGuard @Inject constructor(
    private val platform: IconPlatform,
) {
    private val serial = AtomicReference<Long?>(null)

    fun setSerial(profileSerial: Long?) {
        serial.set(profileSerial)
    }

    fun currentSerial(): Long? = serial.get()

    fun isPrivate(profileSerial: Long): Boolean =
        profileSerial == serial.get() || platform.isPrivateProfile(profileSerial)
}

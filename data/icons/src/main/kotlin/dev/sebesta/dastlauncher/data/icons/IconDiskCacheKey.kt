package dev.sebesta.dastlauncher.data.icons

import java.security.MessageDigest

private const val HASH_ALGORITHM = "SHA-256"
private const val PACKAGE_HASH_HEX_LENGTH = 12
private const val KEY_DIGEST_HEX_LENGTH = 32
private const val HEX_CHARS = "0123456789abcdef"
private const val HIGH_NIBBLE_SHIFT = 4
private const val LOW_NIBBLE_MASK = 0x0F
private const val KEY_FIELD_SEPARATOR = '\u0000'
private const val ICON_FILE_EXTENSION = ".icon"
private const val PIPELINE_VERSION = "glyph-v2"

/**
 * Deterministic disk-cache key for one rendered icon bitmap.
 *
 * Keyed by a SHA-256 hash of `(profileSerial, packageName, activityName, packageLastUpdateTime, packRevision,
 * themedMode, sizePx, mask, shape)` so app updates, icon pack switches, theme toggles, size changes and shape changes
 * each miss stale disk entries.
 */
internal data class IconDiskCacheKey(
    val profileSerial: Long,
    val packageHash: String,
    val digest: String,
) {
    val fileName: String
        get() = "${profileSerial}_${packageHash}_$digest$ICON_FILE_EXTENSION"

    companion object {
        fun of(
            request: IconRequest,
            packageLastUpdateTime: Long,
            packRevision: String,
        ): IconDiskCacheKey {
            val themed = request.style == IconStyle.Monochrome
            val canonical = buildString {
                append(request.id.profileSerial)
                append(KEY_FIELD_SEPARATOR)
                append(request.id.packageName)
                append(KEY_FIELD_SEPARATOR)
                append(request.id.activityName)
                append(KEY_FIELD_SEPARATOR)
                append(packageLastUpdateTime)
                append(KEY_FIELD_SEPARATOR)
                append(packRevision)
                append(KEY_FIELD_SEPARATOR)
                append(themed)
                append(KEY_FIELD_SEPARATOR)
                append(request.sizePx)
                append(KEY_FIELD_SEPARATOR)
                append(request.mask.name)
                append(KEY_FIELD_SEPARATOR)
                append(request.appIconShape.key)
                append(KEY_FIELD_SEPARATOR)
                append(PIPELINE_VERSION)
            }
            return IconDiskCacheKey(
                profileSerial = request.id.profileSerial,
                packageHash = packageHash(request.id.packageName),
                digest = sha256Hex(canonical).take(KEY_DIGEST_HEX_LENGTH),
            )
        }

        fun packageHash(packageName: String): String =
            sha256Hex(packageName).take(PACKAGE_HASH_HEX_LENGTH)

        fun isIconFileName(name: String): Boolean = name.endsWith(ICON_FILE_EXTENSION)

        private fun sha256Hex(input: String): String {
            val bytes = MessageDigest.getInstance(HASH_ALGORITHM).digest(input.toByteArray(Charsets.UTF_8))
            val out = CharArray(bytes.size * 2)
            bytes.forEachIndexed { index, byte ->
                val value = byte.toInt()
                out[index * 2] = HEX_CHARS[(value ushr HIGH_NIBBLE_SHIFT) and LOW_NIBBLE_MASK]
                out[index * 2 + 1] = HEX_CHARS[value and LOW_NIBBLE_MASK]
            }
            return String(out)
        }
    }
}

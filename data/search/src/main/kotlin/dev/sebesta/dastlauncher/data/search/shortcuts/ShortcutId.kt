package dev.sebesta.dastlauncher.data.search.shortcuts

import dev.sebesta.dastlauncher.data.search.SearchEntry

/**
 * The identity of a shortcut row: the profile serial, the package and the launcher's own shortcut id. It is written
 * into [SearchEntry.id], so a row starts its shortcut without the screen ever seeing a platform type.
 */
internal data class ShortcutId(val profileSerial: Long, val packageName: String, val shortcutId: String) {
    override fun toString(): String = "$profileSerial$SEPARATOR$packageName$SEPARATOR$shortcutId"

    companion object {
        private const val SEPARATOR = '|'

        /** Package names cannot contain the separator, so the shortcut id takes whatever follows the second one. */
        private const val PARTS = 3

        fun parse(text: String): ShortcutId? {
            val parts = text.split(SEPARATOR, limit = PARTS)
            if (parts.size != PARTS) return null
            val profileSerial = parts[0].toLongOrNull() ?: return null
            return ShortcutId(profileSerial, parts[1], parts[2])
        }
    }
}

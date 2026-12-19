package dev.sebesta.dastlauncher.data.search.shortcuts

import dev.sebesta.dastlauncher.data.search.SearchEntry

internal data class ShortcutId(val profileSerial: Long, val packageName: String, val shortcutId: String) {
    override fun toString(): String = "$profileSerial$SEPARATOR$packageName$SEPARATOR$shortcutId"

    companion object {
        private const val SEPARATOR = '|'

        private const val PARTS = 3

        fun parse(text: String): ShortcutId? {
            val parts = text.split(SEPARATOR, limit = PARTS)
            if (parts.size != PARTS) return null
            val profileSerial = parts[0].toLongOrNull() ?: return null
            return ShortcutId(profileSerial, parts[1], parts[2])
        }
    }
}

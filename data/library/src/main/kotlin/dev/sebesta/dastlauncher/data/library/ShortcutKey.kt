package dev.sebesta.dastlauncher.data.library

data class ShortcutKey(
    val packageName: String,
    val shortcutId: String,
    val profile: ProfileKind,
) {
    val stableId: String
        get() = "$PREFIX:$profile:${packageName.length}:$packageName:${shortcutId.length}:$shortcutId"

    companion object {
        private const val PREFIX = "shortcut"
        private const val PARTS = 4

        fun packageOf(stableId: String): String? {
            val parts = stableId.split(':', limit = PARTS)
            val length = parts.getOrNull(2)?.toIntOrNull()
            return if (parts.size == PARTS && parts[0] == PREFIX &&
                length != null
            ) {
                parts[PARTS - 1].take(length)
            } else {
                null
            }
        }
    }
}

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

        fun ownerOf(stableId: String): ShortcutOwner? {
            val parts = stableId.split(':', limit = PARTS)
            if (parts.size != PARTS || parts[0] != PREFIX) return null
            val (_, profileName, packageLength, rest) = parts
            val profile = ProfileKind.entries.firstOrNull { it.name == profileName }
            val length = packageLength.toIntOrNull()
            return if (profile == null || length == null) null else ShortcutOwner(rest.take(length), profile)
        }
    }
}

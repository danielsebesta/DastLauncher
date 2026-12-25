package dev.sebesta.dastlauncher.data.backup

object AppListEntry {
    fun write(app: AppReference): String = listOf(app.packageName, app.activityName, app.profileKind.wire)
        .joinToString(SEPARATOR)

    fun read(entry: String): AppReference? {
        val parts = entry.split(SEPARATOR)
        val profile = ProfileKind.entries.firstOrNull { it.wire == parts.getOrNull(PROFILE_PART) }
        val named = parts.size == PARTS && parts[0].isNotBlank() && parts[1].isNotBlank()
        return if (named && profile != null) AppReference(parts[0], parts[1], profile) else null
    }

    private const val SEPARATOR = "/"
    private const val PARTS = 3
    private const val PROFILE_PART = 2
}

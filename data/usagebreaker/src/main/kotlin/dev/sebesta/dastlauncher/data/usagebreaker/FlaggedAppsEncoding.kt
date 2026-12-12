package dev.sebesta.dastlauncher.data.usagebreaker

import dev.sebesta.dastlauncher.core.model.AppEntryId

/**
 * How the flagged set is stored in the preferences DataStore: one string per entry,
 * "packageName/activityName/profileSerial". Package and activity names hold no '/', so the separator is unambiguous;
 * a stored value that does not parse is skipped instead of failing every start.
 */
internal object FlaggedAppsEncoding {
    private const val SEPARATOR = "/"
    private const val FIELD_COUNT = 3

    fun encode(id: AppEntryId): String = id.packageName + SEPARATOR + id.activityName + SEPARATOR + id.profileSerial

    fun encode(ids: Set<AppEntryId>): Set<String> = ids.mapTo(mutableSetOf()) { encode(it) }

    fun decode(stored: Set<String>): Set<AppEntryId> = stored.mapNotNull { decode(it) }.toSet()

    private fun decode(value: String): AppEntryId? {
        val parts = value.split(SEPARATOR)
        if (parts.size != FIELD_COUNT) return null
        val serial = parts[2].toLongOrNull() ?: return null
        if (parts[0].isEmpty() || parts[1].isEmpty()) return null
        return AppEntryId(packageName = parts[0], activityName = parts[1], profileSerial = serial)
    }
}
